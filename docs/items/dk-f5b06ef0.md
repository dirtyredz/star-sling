---
id: dk-f5b06ef0
type: bug
created: 2026-12-28
status: verify
since: 2026-12-28
area: android
priority: P1
rank: zzzzzzzy
parent:
fixes: []
blocked_by: []
relates: []
---

# Updater: Install button is dead while downloading; show progress, then Install

Owner ask (verbatim, 2026-12-28 ~8:59 AM CT): "when downloading an update the \"install button\" doesnt do anything and leads the user to thinking its broken, after hitting download replace with a downloading progress bar, then after downloaded switch to install button".

Intended flow: Download -> button replaced by a progress bar -> Install button that works on the first tap. No dead Install button while downloading.
Validation: on Folkvangr, against a real published release, Download shows progress, Install appears only after the download completes, one tap launches the system installer.
Same release as dk-813a354c and dk-c1888559.
