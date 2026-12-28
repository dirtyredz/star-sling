# Star Sling design comps

A violet sunset, plum outlines and glossy balloons carry through the screens. Player pictures help players recognize their names on either device. All names and scores are examples.

## Combined phone home

[Review the 28 phone screens](combined-home/index.html) or read the [proposal and open decisions](../plans/star-sling-combined-home.md). The static gallery uses relative PNG links. Each article in [the source](combined-home/phones.html) is a 390 × 845 phone. Capture at 2× using the article ID as the PNG filename.

## Accounts & public scores

Open the [nine-sheet review](world-play/index.html) for seven phone sheets (412 × 915) and two portrait wall sheets (1080 × 1920). Each PNG includes review captions below the frames. Scroll sideways or select a sheet to open its full-size PNG. Sheet 09 comes first for the phone footer decision.

Publish the folder with its static index and all nine PNGs. The review host blocks scripts. Keep the titles and captions in the index in sync with `pack.js` when regenerating sheets with `sheets.html`.

The [revised plan](../plans/star-sling-world-play.md) keeps one Play button and one level picker. A saved player can share scores under an automatic name with their existing picture. Sheets 04–06 flag the proposed score rules and random name replacement for owner approval. The wall keeps Device and Family only.

<details>
<summary>Check the review with JavaScript disabled</summary>

From the repo root with Playwright and Chromium available locally, run this with Node in module mode.

```js
import { chromium } from "playwright-core";
import { readdirSync } from "node:fs";
import { pathToFileURL } from "node:url";
import assert from "node:assert/strict";

const dir = "docs/mockups/world-play/";
const pngs = readdirSync(dir)
  .filter((name) => name.endsWith(".png"))
  .sort();
const browser = await chromium.launch({ headless: true });
try {
  const page = await browser.newPage({
    javaScriptEnabled: false,
    viewport: { width: 390, height: 844 },
  });
  await page.goto(pathToFileURL(dir + "index.html").href);
  const sheets = await page.evaluate(() => {
    if (
      document.scripts.length ||
      document.querySelector("section")?.id !== "scores"
    )
      throw Error("Expected static scores first");
    for (const a of document.links) {
      if (
        a.hash &&
        a.href === location.href + a.hash &&
        document.getElementById(a.hash.slice(1))
      )
        continue;
      if (a.querySelector("img")?.src !== a.href) throw Error(a.href);
    }
    return Array.from(document.images, (img) => {
      const link = img.closest("a");
      if (
        !img.complete ||
        !img.naturalWidth ||
        link?.href !== img.src ||
        link.scrollWidth <= link.clientWidth ||
        getComputedStyle(link).overflowX !== "auto"
      )
        throw Error(img.src);
      return img.src;
    }).sort();
  });
  assert.equal(pngs.length, 9);
  assert.deepEqual(
    sheets,
    pngs.map((name) => pathToFileURL(dir + name).href),
  );
  console.log(
    "All nine sheets loaded and scroll horizontally. All links resolve locally.",
  );
} finally {
  await browser.close();
}
```

</details>

## Earlier account screens

Release 1 uses start, Device and Family scores, join, privacy, member controls, leave and the Settings sharing entry. The wall implementation stacks the landscape panels at 1080 × 1920 portrait. See the revised review for current permissions.

Open the [review index](accounts-index.html) or [PNG contact sheet](accounts-overview.png). The first twelve sheets follow the [account plan](../plans/star-sling-accounts.md) in order. Each phone frame is 412 × 915. Read across for related states and alternatives, including the two credential choices and the separate deletion actions. Codes are examples only.

- [Joining](accounts-join.html) and [management](accounts-devices.html) revise S2. Any member can invite, moderate or remove names. Joining unlocks every shared player. Personal saves require [account recovery](accounts-recovery.html).
- [Device settings](accounts-privacy.html) show Family access without a World tab on an under-13 phone.
- Landscape wall views at 960 × 540 cover [entry](accounts-wall-entry.html), [players](accounts-wall-players.html), [restricted scores](accounts-wall-scores.html) and [privacy](accounts-wall-privacy.html). Credentials stay on phones.

The static HTML uses CSS and inline SVG. The PNGs capture headless Chromium. The age groups, consent wording and 30-day erasure target are proposals for review.

## Existing designs

| Screen                                                                                 | Pixels      | Design direction                                                                                        |
| -------------------------------------------------------------------------------------- | ----------- | ------------------------------------------------------------------------------------------------------- |
| [Name picker](name-phone.html) · [PNG](name-phone.png)                                 | 412 × 915   | Recent players, first-name entry and the play button stay above the open keyboard.                      |
| [Phone gameplay](gameplay-phone.html) · [PNG](gameplay-phone.png)                      | 412 × 915   | A star-pivot sling swings beneath the next four balloons in a 30-balloon run.                           |
| [Game over](game-over-phone.html) · [PNG](game-over-phone.png)                         | 412 × 915   | Ava’s rabbit marks her score, the missed balloon and her standing before a replay.                      |
| [Phone leaderboard](leaderboard-phone.html) · [PNG](leaderboard-phone.png)             | 412 × 915   | A podium highlights the top three family bests and marks the current player.                            |
| [Board players](board-players-podium.html) · [PNG](board-players-podium.png)           | 1080 × 1920 | Tap a podium spot or a row to open that player. The footer stays fixed while the roster scrolls.        |
| [Board gameplay](gameplay-board.html) · [PNG](gameplay-board.png)                      | 1080 × 1920 | Oversized corner controls leave the central aiming path clear for a standing player.                    |
| [Board leaderboard](leaderboard-board.html) · [PNG](leaderboard-board.png)             | 1080 × 1920 | Shared rankings use wide rows, large numerals and a broad replay button.                                |
| [Landscape gameplay](gameplay-landscape.html) · [PNG](gameplay-landscape.png)          | 1920 × 1080 | Praise and confetti move beside the balloons to preserve vertical aiming space.                         |
| [Player pictures](avatar-set-phone.html) · [PNG](avatar-set-phone.png)                 | 412 × 915   | Fox, Orbit, DJ, Shark, Arcade, Hawk, Rocket, Ninja, Prism, Viper, Racer and Storm at 68 dp and 38 dp.   |
| [New player](avatar-new-player-phone.html) · [PNG](avatar-new-player-phone.png)        | 412 × 915   | Done dismisses the keyboard and reveals the grid below the typed name. Let’s play confirms the picture. |
| [Change picture](avatar-change-phone.html) · [PNG](avatar-change-phone.png)            | 412 × 915   | Tap Edit under a recent name, then tap a picture to save and close. Tapping the name still starts play. |
| [Chosen pictures](avatar-leaderboard-phone.html) · [PNG](avatar-leaderboard-phone.png) | 412 × 915   | Maya’s Racer helmet follows her to the podium. Smaller pictures identify players in the list.           |
| [Board picker](avatar-picker-board.html) · [PNG](avatar-picker-board.png)              | 1080 × 1920 | Four columns keep all twelve large targets and Back to Family HQ on one screen.                         |

Each HTML file contains static inline SVG. The PNGs capture Chromium headless at the listed sizes with Cooper Black and Segoe UI installed. Use the PNGs for typography reference if those fonts are unavailable.

## Settings and How to play

[Design A](../plans/star-sling-settings-howto.md) keeps Settings in the menu header and inside Pause during a turn. The guide frames are sketches pending the six real game captures described in the plan.

| Screen        | Phone · 412 × 915                                                                   | Wall board · 1920 × 1080                                                            |
| ------------- | ----------------------------------------------------------------------------------- | ----------------------------------------------------------------------------------- |
| Game complete | [HTML](settings/game-complete-phone.html) · [PNG](settings/game-complete-phone.png) | [HTML](settings/game-complete-board.html) · [PNG](settings/game-complete-board.png) |
| Paused        | [HTML](settings/paused-phone.html) · [PNG](settings/paused-phone.png)               |                                                                                     |
| Settings      | [HTML](settings/settings-phone.html) · [PNG](settings/settings-phone.png)           |                                                                                     |
| How to play   | [HTML](settings/how-to-play-phone.html) · [PNG](settings/how-to-play-phone.png)     | [HTML](settings/how-to-play-board.html) · [PNG](settings/how-to-play-board.png)     |
