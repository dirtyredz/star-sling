// Test-only sources and release feed for updater-signer-check.ps1 (dk-90a633b9).
import { execFileSync } from "node:child_process";
import { createHash } from "node:crypto";
import { existsSync, readFileSync, writeFileSync } from "node:fs";
import { createServer } from "node:http";
import { join } from "node:path";

const feed = "127.0.0.1:8765";
const tag = "v0.1.99";
const app = "src/android/app/src/main/";
const settings = app + "kotlin/com/dirtyredz/starsling/settings/";
const update = settings + "update/";
const inspector = update + "PackageInspector.kt";
// The commit that added the Android 9/10 signer fallback, before the move to settings/update/.
const fix = "96cabd0";
const inspectorBeforeMove = settings + "PackageInspector.kt";

const git = (...args) =>
  execFileSync("git", args, { encoding: "utf8", maxBuffer: 64 << 20 });

function patch(file, from, to) {
  const text = readFileSync(file, "utf8").replaceAll("\r\n", "\n");
  if (text.split(from).length !== 2)
    throw Error("Patch does not match once in " + file + ": " + from);
  writeFileSync(
    file,
    text.replace(from, () => to),
  );
}

// Every patch here applies to the old and the fixed build alike.
function testOnly(dir, pin, location) {
  const updater = join(dir, location, "ReleaseUpdater.kt");
  const github = join(dir, location, "GitHubRelease.kt");
  const release = existsSync(github) ? github : updater;
  patch(
    release,
    '"https://api.github.com/repos/$repo/releases/latest"',
    '"http://' + feed + '/latest"',
  );
  patch(
    release,
    '"https://github.com/$repo/releases/download/$tag/"',
    '"http://' + feed + '/download/$tag/"',
  );
  patch(
    release,
    "fun trusted(url: URL) = ",
    'fun trusted(url: URL) = url.authority == "' + feed + '" || ',
  );
  patch(
    updater,
    "verifyPackage(inspector.installed(), inspector.archive(file), BuildConfig.SIGNER_SHA256)",
    [
      "val installed = inspector.installed()",
      "            val archive = inspector.archive(file)",
      '            android.util.Log.i("UpdaterKit", "installed=$installed archive=$archive")',
      "            verifyPackage(installed, archive, BuildConfig.SIGNER_SHA256)",
      '            android.util.Log.i("UpdaterKit", "verified")',
    ].join("\n"),
  );
  patch(
    updater,
    "file.delete()\n            throw error",
    'file.delete()\n            android.util.Log.i("UpdaterKit", "rejected: $error")\n            throw error',
  );
  patch(
    join(dir, app, "AndroidManifest.xml"),
    'android:usesCleartextTraffic="false"',
    'android:usesCleartextTraffic="true"',
  );
  writeFileSync(
    join(dir, "src/android/releases/signing-certificate.json"),
    JSON.stringify({ certificateSha256: pin }) + "\n",
  );
}

function prepare(ref, destination, pin) {
  if (!/^[a-f0-9]{64}$/.test(pin)) throw Error("Expected a certificate digest");
  const sha = git("rev-parse", "--verify", ref + "^{commit}").trim();
  for (const build of ["old", "fixed"]) {
    const dir = join(destination, build);
    const archive = join(destination, build + ".tar");
    git(
      "archive",
      "-o",
      archive,
      "--prefix=" + build + "/",
      sha,
      "src/android",
    );
    execFileSync("tar", ["-xf", archive, "-C", destination]);
    const moved = existsSync(join(dir, inspector));
    const location = moved ? update : settings;
    if (build === "old") {
      const file = join(dir, location, "PackageInspector.kt");
      writeFileSync(file, git("show", fix + "~1:" + inspectorBeforeMove));
      if (moved) {
        patch(
          file,
          "package com.dirtyredz.starsling.settings\n",
          "package com.dirtyredz.starsling.settings.update\n",
        );
      }
    }
    testOnly(dir, pin, location);
    if (build === "fixed") {
      const panel = join(dir, location, "UpdatePanel.kt");
      writeFileSync(
        join(destination, "flow.txt"),
        existsSync(panel) ? "download" : "legacy",
      );
    }
  }
  console.log(
    "source " + sha + ", old = same with PackageInspector.kt before " + fix,
  );
}

function serve(apk) {
  const bytes = readFileSync(apk);
  const digest = createHash("sha256").update(bytes).digest("hex");
  const base = "http://" + feed + "/download/" + tag + "/";
  const routes = {
    "/latest": JSON.stringify({
      tag_name: tag,
      assets: ["star-sling.apk", "SHA256SUMS"].map((name) => ({
        browser_download_url: base + name,
      })),
    }),
    ["/download/" + tag + "/SHA256SUMS"]: digest + "  star-sling.apk\n",
    ["/download/" + tag + "/star-sling.apk"]: bytes,
  };
  createServer((request, response) => {
    console.log(new Date().toISOString(), request.url);
    const body = routes[request.url];
    if (body === bytes) {
      response.writeHead(200, { "Content-Length": bytes.length });
      const chunk = Math.ceil(bytes.length / 16);
      let offset = 0;
      const timer = setInterval(() => {
        response.write(bytes.subarray(offset, offset + chunk));
        offset += chunk;
        if (offset >= bytes.length) {
          clearInterval(timer);
          response.end();
        }
      }, 400);
      response.on("close", () => clearInterval(timer));
      return;
    }
    response.writeHead(body ? 200 : 404);
    response.end(body);
  }).listen(8765, "127.0.0.1", () => console.log("serving", digest));
}

const [command, ...args] = process.argv.slice(2);
if (command === "prepare") prepare(...args);
else if (command === "serve") serve(...args);
else throw Error("Expected prepare <ref> <dir> <pin> or serve <apk>");
