# One phone home

Design for dk-a91298e8, pending approval. [Review the phone screens](../mockups/combined-home/index.html). No wall-board changes. The review assumes online services are enabled and shows the planned public rollout. Accounts are currently off and Android has no World screen yet.

## Owner asks

| Request | Proposed experience |
| --- | --- |
| Combine the two screens | Replace phone entry and the player hub with one home. |
| No name or emoji needed for single player | Play immediately, even offline. No portrait, account, age or name prompt on launch. |
| Pick a name and emoji inside Family or Public | Choose a Family player or nickname and picture after admission. Confirm an automatic public alias and choose a picture after saving. See the decision below. |
| See the full flow before approval | Static phone gallery with separate join, creation, child and account paths. |

## Flow

1. **Home.** Play starts level 1. Show Change level but keep it disabled until level 2. Preserve the first eligible picker per session, selected start and Play again. Results, Levels, Store and Return home from Pause lead straight back. Settings returns to its caller, including Pause. Keep instructions, sound, music, updates, Score sharing and eligible Account & recovery there. Move Save this player and restored player selection into account settings.
2. **Online entry.** Either scores button asks the usual user's device age once if unknown. Skip returns home. Keep the grown-up multiplication check for changes to age or online access, account access and adult roster setup. With access off, offer local play and Settings. Hide Public for Under 13, including after a correction in another window. Keep their verified private Family key-only recovery with accepted terms, no Google or creation.
3. **Family.** Check prior membership on upgrades. Otherwise check a member's single-use code, review rules, then agree and join. Reaccept changed terms before sharing. No account needed. Android currently offers join only. The optional create branch would require adult approval and service support (`createEnabled`), the same rules, explicit creation and then the same picker. Invite from Manage board.
4. Pick an existing member with their shared picture and best, or choose a nickname (2–12 Latin letters, existing filter) and one of 18 pictures. Under 13 can only pick a roster entry or a picture's fixed name. On collision show the existing entry for confirmation. At 32 names offer existing entries only. Keep adult Add family player in Manage board. Never seed a zero. Show unplayed members outside ranking. Preserve Refresh, edit picture, invite, remove and leave consequences.
5. **Public first or later.** Reuse device age or take step 2. Eligible phones (13+) pass the grown-up check, allow saving, then create or recover via configured Google or recovery key. Require a saved copy for a new key and second proof if enrollment needs it. Sign-in attaches nothing. Restore and select by account ID or review and save the phone progress separately. Combining requires a chosen target and preview. Skip completed steps. Allow public scores for the device separately, then confirm the generated alias, picture and explicit sharing for that saved player. Cancel leaves sharing off. Keep withdrawal, block and report inside Public.
6. **Return.** One Play button. A small source label distinguishes phone, Family and account progress. Choose a Family player to play for that board, or select the saved player for personal play. Return to phone play without leaving Family. Never post one run to both histories. Only new eligible server-checked runs from any saved level can rank publicly. Keep checks invisible, with identical play, picker, results and offline copy. Show rank only in Public.

## Continuity and exits

- On upgrade retain the eligible Device primary, otherwise use most recent eligible local history in remembered order. Keep all other records intact and individually available in save review. Hide the old label and picture on home. Retain them privately for review, never auto-publish. Use a stable private slot for fresh installs, never a shared placeholder name. Persist gear even before the first turn.
- Keep bests including real zero, highest reached even on quit, owned and equipped skies, launchers and balloons together under the original storage keys. Highest start remains the greater of reached and floor(best / 30) + 1. Preserve provisional or refused histories through membership retry. Keep Family caches separate, especially for Under 13. Returning members retain their roster selection and picture. Never infer ownership by spelling.
- Personal saves copy Device history and retain the original. Combining takes higher progress and both collections with the chosen player's equipment and picture. Keep labels local. Preview picture changes affecting a saved player before confirmation. Signing out leaves Device and Family intact.
- Back before joining abandons the code. After joining, cancelling the picker retains membership and the previous play source. Resume from Family scores. Discard drafts without posting. Offline, keep Play, levels, gear and cached standings. Retry joins and account setup online. Keep pending Family and account changes in their original queues. Never backfill solo bests into either leaderboard.

## Decisions for approval

- **Public name choice?** Keep the [approved World rules](star-sling-world-play.md#chosen-scope). Accept the generated name or decline, with no typing or reroll. Let the player choose their saved picture here. Free choice of public name would change the prior privacy decision.
- **Create and switch?** Recommend join only until creation is enabled. Then offer adult creation as illustrated. Recommend an explicit return to phone play for joined phones, changing the Family-only play default without adding a Device tab to Scores.
- **Other local players?** Keep one default and preserve older records in save review. Avoid reintroducing a launch chooser. Show unavailable services only when temporarily unreachable, hide unreleased features.

## Validation

For the later build, test fresh offline play through zero, unlock, quit, Store and restart. Upgrade single and multiple histories and compare each score, picture, reached level and inventory. Check Back from every step, pause return, small phones, large text and spoken labels. Exercise expired codes, disabled creation, stale terms, collisions, full boards, reconnect and leave. Inspect requests for child restrictions and cross-history leaks. Test both entry orders, permission changes across windows, cancelled sign-in, restore, merge conflicts, first eligible rank and withdrawal. Verify identical gameplay with sharing on and off and unchanged wall entry on ANU.
