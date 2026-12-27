const pack = {
  access: ['Home & permissions', 'One player', 'Skipped age', 'Device permissions', 'Under 13', 'Public scores unavailable', 'Signed out'],
  saves: ['Save & restore', 'First save', 'Attach one player', 'Combined save', 'Store save pending', 'Restore everyone', 'Same name, separate players'],
  control: ['Account controls', 'Replace key', 'Sign out', 'Delete player', 'Delete all saved players', 'Delete account forever', 'Request help', 'Account deleted'],
  ranked: ['Sharing & ordinary play', 'Sharing off', 'Confirm sharing', 'Player hub', 'Five open levels', 'Level 2 selected', 'Offline play'],
  turns: ['Results', 'Shared', 'Waiting to share', 'Couldn’t share', 'Time expired', 'Started offline'],
  world: ['Scores & safety', 'Ties and own rank', 'Before the first score', 'Report or block', 'Private blocked list', 'My public scores', 'Random replacement', 'Name unchanged', 'Stop sharing', 'Removal pending'],
  board: ['Wall entry & play', 'Device or Family', 'Scrolling roster', 'Player hub', 'Results'],
  family: ['Wall scores & privacy', 'Family scores', 'Settings', 'Sharing & board controls'],
  scores: ['Phone scores', 'Today · Scrolled to players', 'A · Switch player', 'B · Main Menu', 'Graeme’s menu', 'World tab']
}
const eligibility = 'Needs owner OK · Only new turns checked at the start can count. Earlier bests and offline starts stay private.'
const rename = 'Needs owner OK · Players can request another random name and keep their score and rank.'
const review = {
  ranked: {2: eligibility, 4: 'Needs owner OK · All saved levels can count toward public scores.', 6: eligibility},
  turns: {1: eligibility, 2: eligibility, 3: eligibility, 4: eligibility, 5: eligibility},
  scores: {2: 'Needs owner OK · Keep Switch player?', 3: 'Needs owner OK · Use Main Menu?'},
  world: {2: eligibility, 5: rename, 6: rename, 7: rename}
}
