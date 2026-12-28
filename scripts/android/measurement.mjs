import { execFileSync } from "node:child_process";
import {
  existsSync,
  mkdirSync,
  mkdtempSync,
  readdirSync,
  readFileSync,
  renameSync,
  rmSync,
  statSync,
} from "node:fs";
import { hostname } from "node:os";
import { basename, join, resolve } from "node:path";
import { pathToFileURL } from "node:url";
import { refuseWrite } from "../cloudflare/freeze.mjs";

const origin = "https://game-services-staging.dirtyredz60.workers.dev";
const namespace = "com.dirtyredz.starsling";
const options = { encoding: "utf8" };

// Build validation and APK cleanup share this list. Only add to it: kept APKs
// of a removed ref would never expire.
const clients = String.raw`v0\.1\.(?:[1-9]|1[0-2])|a4c7ba1|cb821ba|HEAD`;
const client = new RegExp(`^(${clients})$`);

export function clientRevision(ref) {
  if (!client.test(ref)) throw Error("Unexpected client");
  return ref.startsWith("v") ? "refs/tags/" + ref : ref;
}

export function prepare(ref, dir) {
  const revision = clientRevision(ref);
  const sha = execFileSync(
    "git",
    ["rev-parse", "--verify", revision + "^{commit}"],
    options,
  ).trim();
  const archive = join(dir, "client.tar");
  execFileSync("git", ["archive", "-o", archive, sha, "src/android"]);
  execFileSync("tar", ["-xf", archive, "-C", dir]);
  const cwd = join(dir, "src/android");
  const gradle = readFileSync(join(cwd, "app/build.gradle.kts"), "utf8");
  if (
    !gradle.includes('environmentVariable("STAR_SLING_API_BASE")') ||
    !gradle.includes('applicationIdSuffix = ".debug"')
  )
    throw Error("Unknown build contract");
  return { cwd, sha, env: { ...process.env, STAR_SLING_API_BASE: origin } };
}

// Only names retain() writes: the ref, then mkdtemp's six characters.
const keptApk = new RegExp(String.raw`^(${clients})-[A-Za-z0-9]{6}\.apk$`);
const keptFor = 7 * 24 * 60 * 60 * 1000;

function prune(destination, latest) {
  for (const name of readdirSync(destination)) {
    const apk = join(destination, name);
    if (
      name !== basename(latest) &&
      keptApk.test(name) &&
      Date.now() - statSync(apk).mtimeMs > keptFor
    )
      rmSync(apk);
  }
}

// compile returns the verified APK; only that file outlives the build tree.
export function retain(ref, destination, compile) {
  clientRevision(ref);
  const dir = mkdtempSync(join(destination, ref + "-"));
  try {
    const kept = dir + ".apk";
    renameSync(compile(prepare(ref, dir)), kept);
    prune(destination, kept);
    return kept;
  } finally {
    rmSync(dir, { recursive: true, force: true });
  }
}

export function verify(dex, id) {
  if (
    !dex.includes(origin) ||
    dex.includes("starsling.dirtyredz.com") ||
    !dex.includes(id)
  )
    throw Error("Expected isolated measurement APK");
}

function checkApk(apk, id) {
  const manifest = execFileSync(
    join(process.env.ANDROID_HOME, "build-tools/35.0.0/aapt.exe"),
    ["dump", "badging", apk],
    options,
  );
  if (
    !manifest.startsWith("package: name='" + id + "'") ||
    !manifest.includes("application-debuggable")
  )
    throw Error("Unexpected application ID or signing variant");
  const dex = execFileSync("tar.exe", ["-xOf", apk, "classes*.dex"], {
    maxBuffer: 256 << 20,
  });
  verify(dex, id);
}

function build(ref) {
  const cache = "G:/star-sling-ci/cache/gradle/wrapper/dists/gradle-8.13-bin";
  const cached = readdirSync(cache)
    .filter((name) => /^[a-z0-9]+$/.test(name))
    .map((name) => join(cache, name, "gradle-8.13/bin/gradle.bat"))
    .find((path) => existsSync(path));
  if (!cached) throw Error("Missing offline Gradle 8.13");
  const kept = retain(ref, resolve(".tmp"), ({ cwd, sha, env }) => {
    console.log(ref, sha);
    execFileSync(
      "cmd.exe",
      [
        "/d",
        "/c",
        cached +
          " :app:assembleDebug -PfixtureMode=false --offline --no-daemon --no-configuration-cache",
      ],
      { cwd, env, stdio: "inherit" },
    );
    const apk = join(cwd, "app/build/outputs/apk/debug/app-debug.apk");
    checkApk(apk, namespace + ".debug");
    return apk;
  });
  console.log(kept);
}

export function device(run, inspect, serial, variant, action, ...args) {
  if (!/^emulator-\d+$/.test(serial) || !["debug", "staging"].includes(variant))
    throw Error("Use an ANU emulator and a measurement package");
  const id = namespace + "." + variant;
  const adb = (cmd, input) => run(["-s", serial, ...cmd], input);
  const shell = (...cmd) => adb(["shell", "-T", ...cmd]);
  if (["phone", "wall", "seed"].includes(action)) inspect(serial, id);
  if (action === "install") {
    checkApk(args[0], id);
    adb(["install", "-r", args[0]]);
  } else if (action === "seed") {
    const [file, role] = args;
    const devices = JSON.parse(readFileSync(file, "utf8"));
    const token = devices.find((d) => d.label === role)?.token;
    if (
      !["phone", "wallboard", "stranger"].includes(role) ||
      !/^(?:[0-9a-f-]{36}){2}$/.test(token)
    )
      throw Error("Expected synthetic devices.json");
    shell("am", "force-stop", id);
    shell("run-as", id, "mkdir", "-p", "shared_prefs");
    adb(
      [
        "shell",
        "-T",
        "run-as",
        id,
        "sh",
        "-c",
        "'set -C; cat > shared_prefs/device.xml'",
      ],
      '<map><string name="token">' + token + "</string></map>\n",
    );
  } else if (["phone", "wall"].includes(action)) {
    shell(
      "am",
      "start",
      "-S",
      "-W",
      "-n",
      id + "/" + namespace + ".MainActivity",
      "--ez",
      namespace + ".extra.BOARD_MODE",
      String(action === "wall"),
    );
  } else if (action === "trace" && variant === "staging") {
    adb(["logcat", "-v", "monotonic", "-s", "SlingScores:I"]);
  } else throw Error("Expected install, seed, phone, wall or staging trace");
}

function installed(serial, id) {
  const path = execFileSync(
    "adb.exe",
    ["-s", serial, "shell", "pm", "path", id],
    options,
  ).trim();
  if (!/^package:\/data\/app\/\S+\/base\.apk$/.test(path))
    throw Error("Expected one installed APK");
  const apk = resolve(".tmp", serial + ".apk");
  execFileSync("adb.exe", ["-s", serial, "pull", path.slice(8), apk]);
  checkApk(apk, id);
}

if (
  process.argv[1] &&
  import.meta.url === pathToFileURL(process.argv[1]).href
) {
  // A seeded or launched client uploads scores to the staging Worker.
  const [command, ...args] = process.argv.slice(2);
  // For device commands that is: serial variant action.
  refuseWrite(["seed", "phone", "wall"].includes(args[1]));
  if (
    hostname().toLowerCase() !== "anu" ||
    !process.cwd().toLowerCase().startsWith("g:\\star-sling-ci\\")
  )
    throw Error("Run only in the ANU project workspace");
  mkdirSync(".tmp", { recursive: true });
  if (command === "build") build(...args);
  else
    device(
      (cmd, input) =>
        execFileSync("adb.exe", cmd, {
          input,
          stdio: input ? ["pipe", "ignore", "inherit"] : "inherit",
        }),
      installed,
      command,
      ...args,
    );
}
