---
id: dk-7d4aa9a9
type: task
created: 2026-12-27
status: done
since: 2026-12-28
area:
priority: P2
rank: zzzzzzzt
parent:
fixes: []
blocked_by: []
relates: []
---

# Move save-status wording out of ProfileSelection and share the equip operation on Inventory

Release 1 reviews: ProfileSelection.kt both serializes protected player records and formats save messages; ProtectedPlayers Progress.equip repeats the price, ownership and slot logic in PlayerInventory.kt.
