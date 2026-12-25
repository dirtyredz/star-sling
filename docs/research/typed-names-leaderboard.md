# Typed display names on Star Sling leaderboards: what it really takes

_Research date: 2026-12-24. Method: adversarial investigation, with one researcher arguing for typed names and one against, over two rounds, plus director spot-checks of the decisive quotes. This is not legal advice; it summarises primary regulatory and policy text for a product decision._

## Question & decision at stake

Star Sling is a free cartoon slingshot/balloon game for Android with no ads and no purchases, made by a solo developer. Kids and adults both play it. Today players type a first name, and it shows on a family leaderboard. The public release adds private boards joined by a code, and possibly a worldwide board. The owner wants players to **type** their own display names.

**Decision:** which naming system ships, on which board, and the minimum features each option needs to stay within US COPPA and Google Play policy.

Options compared:
1. Audience includes kids; typed names everywhere, plus moderation.
2. Declare the game 13+.
3. A hybrid: word-list names (for example "Swift Fox 42"), typed names on private boards only, and/or typed names behind a filter, report/block and manual approval.

## Bottom line

**Confidence: Medium-High.** It is High on the 13+ point and on the hybrid being safe. It is Medium on exactly how Google would scope a name-only board.

- **Declaring 13+ (option 2) is not an escape.** A cartoon balloon game will almost certainly be judged as appealing to children, by Google and under COPPA's own factors (which include "animated characters"). Misdeclaring the audience risks rejection or removal. Treat the game as a mixed audience that includes kids.
- **Typed names are legal for a kids-included game, with conditions.** It takes no parental consent as long as two things hold:
  - The name is an anonymous nickname that cannot be used to contact anyone. The game has no chat or messaging.
  - Personal information (full names, emails, phone numbers, handles) is stripped out *before* anything is shown, and deleted from records.
  - In 2013 the FTC said in writing that anonymous screen names may be used "for public display." In 2025 it explicitly declined to make all screen names personal information.
- **Under Google Play, a shown typed name is user-generated content (UGC).** That triggers several requirements:
  - terms the player accepts
  - moderation
  - in-app reporting, plus blocking on public boards
  - probably the Families rules for "social features": an online-safety reminder and a way for a parent to switch the feature off
- **The real cost is not legal paperwork but moderation.** It grows with audience size:
  - **Private join-code boards:** small, known audiences. Typed names here are cheap and defensible.
  - **Worldwide board:** a filter alone will leak, and manual approval becomes a daily job with no end.
  - Every big kid-facing game reviewed **defaults** under-13 players to generated or restricted names on open audiences: Epic, Innersloth (Among Us) and SYBO (Subway Surfers).

**Recommendation: option 3 as a split.**
- **Private join-code boards:** typed names, with a filter, report and hide, and a parent on/off switch.
- **Worldwide board:** a *rich* word-list name picker (the player chooses from shuffled adjective + creature + colour combinations, so it doesn't feel boring).
- **Possible later step:** typed names on the worldwide board only for users the Play Age Signals API reports as 18+. Hold this until the private boards show what moderation load really looks like.

## The case for (claims that survived scrutiny)

1. **A screen name is personal information only when it "functions in the same manner as online contact information."** Online contact information means an email address or any substantially similar identifier that permits direct contact. A leaderboard nickname in a game with no messaging permits no contact.
   - Source: 16 CFR 312.2, current text as amended in 2025.
2. **In 2025 the FTC deliberately left this unchanged.** It "will not amend the definitions of personal information or online contact information at this time." Its reasons:
   - A change would push operators to "treat all screen and user names as personal information."
   - There was insufficient evidence that children reuse exact usernames across services.
   - A footnote acknowledges operators "collect an anonymous username or screen name precisely to avoid collecting personal information."
   - Source: 90 FR 16918, 2025-04-22, around pp. 16929-16930. Effective 2025-06-23; compliance date 2026-04-22, so it is in force now.
3. **The FTC has expressly approved anonymous names for public display.** It "believes the description permits operators to use anonymous screen and user names in place of individually identifiable information, including use for content personalization, filtered chat, for public display on a Web site or online service, or for operator-to-user communication via the screen or user name."
   - Source: 78 FR 3972, 2013-01-17, p. 3979. Director spot-checked this verbatim on 2026-12-24.
   - This is the strongest single piece of evidence in the investigation.
4. **"Delete before public" is a written safe harbor.** Under the 312.2 definition of "collects", an operator "shall not be considered to have collected" personal information if it "takes reasonable measures to delete all or virtually all personal information from a child's postings before they are made public and also to delete such information from its records."
   - A pre-display filter plus purging rejected names fits this. Rejected names must be deleted, not just hidden.
5. **Score tracking keyed to a device or account ID fits the internal-operations exception.** 312.5(c)(7) requires a notice but no parental consent. FTC FAQ J.8 lists preserving "game scores" as internal operations.
6. **A first name alone is not on the personal-information list.** The rule lists "a first and last name" (312.2(1)).
7. **Google scales its UGC requirements by type.**
   - Moderation is "as is reasonable and consistent with the type of UGC hosted."
   - Apps whose users are identified "through verification or offline registration" must provide reporting. Apps with "publicly accessible UGC" must provide reporting *and* blocking.
   - A join-code family board is arguably close to the first tier. That is an analogy, not Google's wording.
   - Source: Play UGC policy (answer/9876937), spot-checked 2026-12-24.
8. **Industry precedent supports typed names that are filtered or approved:**
   - **PBS KIDS:** children type custom usernames that are "moderated with the aim of preventing ... any personal information" (privacy policy, last modified 2020-05-12, still live).
   - **SYBO (Subway Surfers):** typed nicknames limited to 2-15 Latin letters, filtered, reportable, and replaced with generic names on violation (help page updated about Nov 2026).
   - **Nintendo:** nicknames are filtered (shown as "???") and names can be reported. Animal Crossing multiplayer is limited to friends or a Dodo Code, which is close to a join code.
   - **Animal Jam and Club Penguin:** names were approved by humans before display. Animal Jam shows "New Jammer" until approved (secondary sources only).
9. **Typed names with parental consent are a known pattern.** Epic's Cabined Accounts and Innersloth both default to generated names and unlock custom names through a parent, using KWS (Kids Web Services). KWS parent verification has been free since 2021; it is now an Epic subsidiary.
10. **Google now offers an age-bracket signal.** The Play Age Signals API opened to all developers in July 2026. It returns 0-12 / 13-15 / 16-17 / 18+ plus supervised status, so a feature can be gated by age without building a custom age screen.

## The case against (claims that survived scrutiny, with severity)

1. **Declaring 13+ won't escape the rules. Severity: blocker for option 2 used alone.**
   - **Google Play:** Google reviews whether the declared audience is accurate. It may reject apps with "youthful animation or young characters" that aren't in Families, and misrepresentation can lead to removal (answer/9867159).
   - **COPPA:** the "directed to children" factors include "use of animated characters or child-oriented activities" (312.2).
   - **Enforcement:** the FTC's HoYoverse (Genshin Impact) case cited cartoon-style marketing ($20M, FTC blog 2025-01-17).
   - **Families policy:** it also requires the app to comply with COPPA, so "we're free, not commercial" gives no shelter on Play.
2. **A free-text box will collect real personal information unless it is filtered. Severity: major on a worldwide board, moderate on private boards.**
   - A typed name becomes personal information in three concrete cases:
     - (a) a child types a first and last name;
     - (b) a child types a reused handle, email, phone number or Discord-style tag, which then works as contact information;
     - (c) the name is combined with other personal information the game holds.
   - Under COPPA, showing personal information on a public board counts as "disclosure."
3. **Google treats a shown name as UGC, with real duties. Severity: major on a worldwide board.**
   - UGC is content users contribute and others can see.
   - Required for every UGC app:
     - the player accepts terms of use before creating content;
     - objectionable content is defined;
     - ongoing moderation;
     - in-app reporting, plus blocking on public boards;
     - action against offending content and users.
   - Google lists "lack sufficient safeguards against threats, harassment, or bullying, particularly toward minors" as a violation.
4. **The Families "social feature" rules probably apply to typed names. Severity: moderate.**
   - A social feature is "any additional app functionality that enables users to share freeform content or communicate with large groups of people."
   - If children are in the audience, Google requires three things:
     - an in-app online-safety reminder;
     - a way for adults to manage the feature (for example an on/off switch);
     - adult action before children can exchange personal information.
   - A typed name shown to everyone plausibly fits "share freeform content." Word-list names plausibly don't.
   - Source: Families policy (answer/9893335).
5. **The 2025 COPPA amendments add written obligations once any child's personal information is collected. Severity: moderate for a solo developer.**
   - What is added: a written information security program (312.8) and a written data-retention policy, published in the privacy notice (312.10).
   - A persistent identifier is itself personal information, so these arguably apply even with the internal-operations exception. They scale with "size, complexity."
6. **The big kid-facing games restrict names by default. Severity: major as a benchmark.**
   - Epic Cabined Accounts are "assigned an auto-generated display name."
   - Among Us gives randomized names unless a guardian grants a custom one.
   - SYBO: "Due to legal restrictions, players under 13 have limited options when creating a Player Name."
   - Roblox's under-13 filters are "even stricter and include any potentially identifiable personal information."
   - These companies have legal teams and still chose generated names as the default for children.
7. **Moderation is adversarial and the free tooling is going away. Severity: major on a worldwide board.**
   - Google's Perspective API shuts down **2026-12-31**, and new quota requests stopped in February 2026. Do not build on it.
   - Filters fail both ways. Roblox has false positives, and a Subway Surf City leaderboard showed an offensive username (weak, consumer-complaint source).
   - A worldwide board brings leetspeak, Unicode lookalike characters and many languages.
8. **Data safety and account side effects. Severity: minor.**
   - A nickname must be declared as "Name" in the Play Data safety form (answer/10787469).
   - If boards use accounts, Play requires in-app account deletion plus a web deletion link (answer/13327111).
9. **US state app-store laws. Severity: moderate, unsettled; secondary sources only.**
   - Texas's App Store Accountability Act was enjoined in December 2025. The Fifth Circuit stayed that injunction in mid-2026, so the law is reportedly in effect.
   - It requires developers to use store age data and to notify the store of "significant changes" such as new data collection, which could mean adding typed names after launch.
   - Utah, Louisiana and Alabama have similar laws.
   - Separately, reading Age Signals and getting back an under-13 bracket gives the developer *actual knowledge* of that user's age.
10. **The penalty ceiling** is $53,088 per violation (16 CFR 1.98, effective 2025-01-17). The 2026 adjustment was reportedly skipped. Enforcement against a tiny no-revenue developer is unlikely, but the ceiling is real.

## Genuine conflicts & how I weighed them

| Conflict | For | Against | Verdict |
|---|---|---|---|
| Is a typed nickname stored next to a device or account ID "personal information" by combination, which would void the internal-operations exception? | Not for anonymous names. | Arguably yes, under the catch-all in 312.2 (the "combines with an identifier" clause). | **The "for" side wins on evidence quality.** The FTC's 2013 statement explicitly allows anonymous names "for public display" and with personalization. The 2025 preamble treats a name as personal information only when combined with *other personal information*. The against side's own research found no FTC text supporting its reading, so it stays a tail risk. The safeguard is to keep names anonymous by filtering out full names and contact strings. |
| Do join-code boards need blocking, or only reporting? | Specified users → reporting only. | The general requirement includes blocking. | **Unresolved but cheap to settle in practice.** Build a per-viewer "hide this player" control anyway. It costs little and satisfies either reading. |
| Is the industry norm "no typed names for kids"? | Typed names are fine with a filter, approval or consent. | Big games default to generated names. | **Both are true, as three tiers.** (1) Generated names as the default for open audiences with no consent. (2) Typed names that are filtered or approved, where audiences are smaller or moderation is staffed. (3) Free custom names behind verified parental consent. Star Sling's private boards fit tier 2. A worldwide board run by one person fits tier 1. |
| Are typed names a Families "social feature"? | Unconfirmed. | Plausibly yes. | **Assume yes.** The reminder screen and parent switch are cheap. Being wrong costs a rejection. |

## Where each side overreached

- **For side:**
  - It suggested join-code boards fall under Google's "offline registration" tier. That is analogy, not policy text.
  - It said solo moderation is "small." That holds for private boards but not for a worldwide board, where pre-approval means a daily queue and a waiting period before a new name appears.
  - Its KWS claim (free parental consent) rests on a 2021 announcement with a 2024 note. It has no evidence KWS works for a game without player accounts.
- **Against side:**
  - Round 1 rated typed names a COPPA "blocker." It then conceded the FTC deliberately protected anonymous screen names, and the 2013 public-display statement undercuts that rating. I discounted it to "major, if unfiltered."
  - The combination theory is the researcher's own inference with no FTC support. I treat it as a tail risk.
  - The Texas law is supported only by law-firm and news summaries, and it is under appeal. I flag it rather than weigh it heavily.
  - Enforcement precedents (Epic $275M, HoYoverse $20M) involve large commercial operators with chat, ads or loot boxes. They show the direction of enforcement, not the likely exposure for this game.

## Options: verdict and minimal feature set

**Shared baseline for any public release that shows names to other players:**
- Set the Play target audience to include under-13s (mixed audience), and complete the Families declarations truthfully.
- A privacy policy with a COPPA-style notice covering:
  - what is collected (nickname, scores, install or account ID);
  - the internal-operations use;
  - no third parties;
  - the retention period.
- A short written security note and retention policy (2025 rule, 312.8 and 312.10). Keep it proportional.
- Data safety form: declare "Name" and the app/device identifier.
- If accounts exist, in-app account deletion plus a web deletion link.
- No chat, no messaging, no links, no profile pages. This is what keeps names from working as "online contact information."
- Owner-side tools: remove a name, reset it to a generated one, and ban a device or account.

### Option 1: kids included, typed names everywhere, with moderation

**Verdict:** legal and Play-compliant, but only with pre-approval on the worldwide board. Highest ongoing burden.

Minimum features:
- **Filter before display.** Enforce it server-side, not only in the client:
  - letters only, 2-12 characters, a single word (blocks "First Last");
  - reject digits (phone numbers, ages, years);
  - reject `@`, URLs and Discord-style tags;
  - a profanity list including leetspeak variants;
  - fold Unicode lookalike characters (or allow Latin letters only).
- **Delete rejected input.** Do not store it.
- **Manual approval queue for the worldwide board.** Show a generated placeholder name until a human approves.
- **Terms of use** accepted before the first name is entered.
- **In-app reporting** on every visible name; the owner acts on reports.
- **Per-viewer block or hide** for other players.
- **Families social-feature pieces:**
  - an online-safety reminder before entering a name ("don't use your real full name");
  - a parent-gated switch that turns typed names off and falls back to word-list names. The gate must be a neutral adult check, not a "are you over 13?" box.

### Option 2: declare 13+

**Verdict:** not viable on its own. The game's art style pulls it back into Families. The only honest route to 13+ is to re-skin the game away from child appeal, which contradicts the product. If declared mixed-audience with a neutral age screen, under-13 users still need the option 1 or option 3 treatment.

Minimum features, if pursued anyway:
- a neutral age screen (no drop-down limited to 13+ birth years, no threshold checkbox);
- everything in option 1 or 3 for users who say they are under 13.

### Option 3: hybrid (recommended)

**Verdict:** the best balance of fun, safety and solo-developer workload.

- **Private join-code boards: typed names.**
  - The same pre-display filter as option 1, with rejected input deleted.
  - Terms of use accepted.
  - Report plus per-viewer hide.
  - A board owner (the code creator) can remove a member's name.
  - Online-safety reminder; parent-gated switch for typed names.
  - No manual approval queue needed at family scale. Add one only if reports show up.
- **Worldwide board: word-list names.**
  - The player picks from shuffled sets (adjective + creature + optional colour or number), for example "Swift Fox 42" or "Brave Comet Otter."
  - The word list is curated and checked for accidental bad combinations.
  - This is not freeform content, so Families social-feature and UGC duties are minimal. Keep reporting anyway; it is cheap.
  - **To answer "boring":** use large themed word banks that fit the game (balloons, stars, space critters), a re-roll button, and unlockable words earned in play.
- **Possible later step:** typed names on the worldwide board only for users Age Signals reports as 18+ and unsupervised, with the full option 1 filter plus an approval queue. Defer until private-board data shows the real moderation load. Note this creates actual knowledge of under-13 users and possible Texas-law obligations.
- **Today's family board:** once published, the same filter and reminder apply to it as well.

## Open questions & what would resolve them

1. **Does Google count a name-only leaderboard as a Families "social feature," and are join-code boards the "specified users" tier?** Resolve by asking Google Play developer support, or by submitting to closed testing and reading review feedback. Ship the cheap safeguards either way.
2. **Are Play Games Services leaderboards and sign-in allowed in a kids-included app?** No primary text was found. Resolve via the Play Families SDK list or support before relying on PGS profile names. Using PGS names could hand naming to Google.
3. **Does COPPA's "commercial" operator definition cover a free, no-revenue family game?** Untested, and irrelevant on Play, because the Families policy requires COPPA compliance anyway.
4. **The current status of the Texas app-store law, and the effective dates in Utah, Louisiana and Alabama.** Resolve with the statute text and the Fifth Circuit docket before launch.
5. **Can KWS issue consent for an app without player accounts?** Only relevant if typed names on the worldwide board are ever offered to under-13s. Resolve with KWS developer documentation.
6. **Not researched or verified:** Minecraft/Xbox child gamertag rules (no primary page found); whether Niantic Kids trainer names are typed; Animal Jam's official approval page (site unreachable); the unread portions of the 2025 preamble.
7. **Out of scope:** GDPR and the UK Children's Code (digital-consent ages 13-16). These need checking if the worldwide board is open to EU or UK players.

## Sources

Primary unless marked. Dates are publication or last-updated dates where shown; Google pages show none beyond a 2026 copyright footer and were fetched 2026-12-24.

- 16 CFR 312.2 definitions (current, 2025-amended), https://www.law.cornell.edu/cfr/text/16/312.2
- 16 CFR 312.5 (parental consent; (c)(7) internal operations), https://www.law.cornell.edu/cfr/text/16/312.5
- COPPA final rule, 90 FR 16918, 2025-04-22 (effective 2025-06-23, compliance 2026-04-22), https://www.govinfo.gov/content/pkg/FR-2025-04-22/html/2025-05904.htm ; https://www.federalregister.gov/documents/2025/04/22/2025-05904/childrens-online-privacy-protection-rule
- COPPA final rule, 78 FR 3972, 2013-01-17 (p. 3979 anonymous names "for public display"; director spot-checked), https://www.govinfo.gov/content/pkg/FR-2013-01-17/html/2012-31341.htm
- FTC "Complying with COPPA: FAQ" (D.6, D.7, H.3, J.5, J.8; banner notes the 2025 amendment), https://www.ftc.gov/business-guidance/resources/complying-coppa-frequently-asked-questions
- FTC civil penalty, 16 CFR 1.98 (2025-01-17), https://www.ecfr.gov/current/title-16/chapter-I/subchapter-A/part-1/subpart-L/section-1.98
- FTC v. Epic Games press release, 2022-12-19 (stale but the leading case), https://www.ftc.gov/news-events/news/press-releases/2022/12/fortnite-video-game-maker-epic-games-pay-more-half-billion-dollars-over-ftc-allegations
- FTC blog on HoYoverse, 2025-01-17, https://ftc.gov/business-guidance/blog/2025/01/level-tips-businesses-ftcs-settlement-genshin-impact-developer-hoyoverse
- Google Play UGC policy (spot-checked), https://support.google.com/googleplay/android-developer/answer/9876937
- Google Play Families policy, https://support.google.com/googleplay/android-developer/answer/9893335
- Google Play Target audience and content, https://support.google.com/googleplay/android-developer/answer/9867159
- Google Play Data safety data types, https://support.google.com/googleplay/android-developer/answer/10787469
- Google Play account deletion requirement (enforced from 2024-05-31), https://support.google.com/googleplay/android-developer/answer/13327111
- Play Age Signals API, https://developer.android.com/google/play/age-signals/overview ; blog post 2026-07, https://android-developers.googleblog.com/2026/07/google-play-age-signals-api-safer-experiences.html
- Perspective API shutdown notice (ends 2026-12-31), https://perspectiveapi.com/
- Epic Cabined Accounts, https://safety.epicgames.com/cabined-accounts ; https://www.epicgames.com/site/en-US/cabinedaccounts
- Innersloth privacy policy (effective 2023-07-01), https://innersloth.com/privacy.php ; FAQ https://innersloth.com/faq/
- Roblox safety FAQs, https://about.roblox.com/en-nz/safety-faqs
- PBS KIDS privacy policy (2020-05-12), https://api.pbskids.org/privacy
- SYBO Subway Surfers name help (about Nov 2026), https://sybo.helpshift.com/hc/en/5-subway-surfers/faq/229-how-to-change-my-profile-name
- Nintendo nickname filter, https://www.nintendo.com/au/support/articles/user-nickname-is-displayed-as-question-marks-on-nintendo-switch-2/ ; Animal Crossing reporting guide, https://en-americas-support.nintendo.com/app/answers/detail/a_id/49140
- Niantic Kids FAQ (about Feb 2026), https://niantic.helpshift.com/hc/en/6-pokemon-go/faq/4111-niantic-kids-frequently-asked-questions
- KWS free parent verification (2021-09-30, Jan 2024 update), https://www.epicgames.com/site/news/epic-games-and-superawesome-offer-free-parent-verification-for-all-developers
- Secondary: Texas App Store Accountability Act status, MoFo (updated 2026-06-10), https://www.mofo.com/resources/insights/251111-texas-targets-app-stores-with-new-accountability-law ; FPF (2026-06-03), https://fpf.org/blog/comparing-enacted-app-store-accountability-acts/
- Secondary/weak: Animal Jam "New Jammer" approval (2022 blog), https://motleychricand.blogspot.com/2022/05/how-to-get-rid-of-new-jammer-on-animal.html
