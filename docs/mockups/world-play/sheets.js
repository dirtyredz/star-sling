const key = location.search.slice(1) || 'access'
const wall = ['board','family'].includes(key)
const b = (label,c='') => `<button class="${c}">${label}</button>`
const go = t => b(t,'gold'), danger = t => b(t,'red')
const card = (...content) => '<section>'+content.map(t=>t.startsWith('<')?t:'<p>'+t+'</p>').join('')+'</section>'
const pair = (...content) => '<div class="pair">'+content.join('')+'</div>'
const title = t => '<h2>'+t+'</h2>'
const note = (t,c='') => `<aside class="${c}">${t}</aside>`
const ok = t => note(t,'ok')
const pic = (id='Fox',n=92) => `<svg class="hero" width="${n}" height="${n}" viewBox="-60 -60 120 120"><use href="#${id}"/></svg>`
const row = (name,sub,score='',id='Fox') => `<div class="row">${pic(id,52)}<div><b>${name}</b><small>${sub}</small></div><strong>${score}</strong></div>`
const tabs = (selected,items=['Device','Family','World']) => '<nav>'+items.map(t=>`<span class="${selected===t?'on':''}">${t}</span>`).join('')+'</nav>'
const game = '<i></i><span>⚙ Settings</span>'
const hq = '<span>Back to Family HQ</span><span>⚙ Settings</span>'
const back = b('Back to Zavi','cream')
const decor = [...document.querySelectorAll('#decor svg')].map(s=>s.outerHTML).join('')
function screen(name,status,body,style='') {
  const header = status.startsWith('<') ? status : '<span>← Back</span>'+status
  return `<article class="${style}"><header>${header}</header>${decor}<h1>${name}</h1><main>${body}</main></article>`
}
const alias = 'Amber Comet 047', other = 'Blue Nova 082'
const local = row('Zavi','This phone · Level 5',134)
const saved = row('Zavi','Account · Level 4',104,'Orbit')
const second = row('Kivo','Account · Level 3',78,'DJ')
const cancel = b('Cancel')
const art = (t,i) => `<svg class="gear" viewBox="0 0 112 76"><use href="#item${t}${i}"/></svg>`
function store() {
  const items = ['Star Sling','Sunstrike','Ice Shard','Moonbeam'].map((name,i)=>
    card(art(1,i),'<b>'+name+'</b>',i<2?'Unlocked':'Free',i===1?b('✓ Selected','ok'):b(i?'Unlock & use':'Select'))).join('')
  return screen('Store','<span>← Back</span><span>'+pic('Fox',32)+' Zavi</span>',
    tabs('Launchers',['Backgrounds','Launchers','Balloons'])+'<div class="items">'+items+'</div>'+
    note('Waiting to save Sunstrike · Last saved at 14:32. We’ll try again when you’re online.')+
    back+'<small>Unlocked items belong to Zavi.</small>','store')
}
function loadout() {
  return ['Beacon Bay','Sunstrike','Smiles'].map((name,t)=>
    '<div class="loadout">'+art(t,t===1?1:0)+'<div>✓ '+['Backgrounds','Launchers','Balloons'][t]+'<br><b>'+name+'</b></div></div>').join('')
}
function hub(level,offline=false) {
  const details = wall ? 'Comet Club' : 'Best 134 · '+(level?'Level '+level:'5 levels open')
  return screen('Star Sling',wall?hq:game,
    card(row('Zavi',details),loadout(),b('Open Store','ok'))+
    (offline?note('Offline · Your score will save on this phone.'):'')+
    b('▶ Play','gold play')+b('Change level','cream')+b('Switch player','cream'),'hub')
}
function result(status='') {
  return screen('Game complete!',wall?hq:game,
    card(pic(),title('Zavi’s score'),'<strong>★ 92 ★</strong><p>Total balloons popped</p>',
      wall?'★ New personal best! ★<br>Your best　92<br>Family rank　#3':'Your best　134<br>Device rank　#1'+
        note(status,status.startsWith('Score shared')?'ok':''))+
    go('Play again')+b(wall?'Family scores':'Scores','cream')+back,'result')
}
const publicRow = row(alias,'Rank #124 · Public best',92)
const players = [
  [1,'Lorelei','Fox',416],
  [2,'Graeme','Orbit',352],
  [3,'David','DJ',258]
]
function scoresPage(status,body) {
  const header = '<header><span class="gold">←</span><div><h1>Scores</h1>'+status+
    '</div><span>↻</span><span>⚙</span></header>'
  return '<article class="scores">'+header+'<main>'+body+'</main></article>'
}
const updated = '<em>✓</em> Family scores updated'
const badge = rank => '<b class="rank">#'+rank+'</b>'
const levelLabel = best => 'Level '+(Math.floor(best/30)+1)
function today() {
  const rows = players.map(([rank,name,id,best])=>
    '<div><div class="row">'+badge(rank)+pic(id,40)+'<div><b>'+name+'</b><small>'+levelLabel(best)+
    '</small></div><strong>'+best+'</strong></div>'+go('Play as '+name)+
    pair(b('Hide here'),b('Report','cream'))+'</div>').join('')
  return scoresPage(updated,'<section class="today">'+rows+'</section>'+b('Switch player','cream'))
}
function scoreLine([rank,name,id,best],family=false,open=false) {
  return '<div class="standing'+(open?' selected':'')+'">'+badge(rank)+pic(id,36)+
    '<b>'+name+'</b>'+(family?'<small>'+levelLabel(best)+'</small>':'')+
    '<strong>'+best+'</strong>'+b(open?'×':'⋯','more')+'</div>'
}
function familyScores(footer,menu=false) {
  const rows = players.map(player=>{
    const open = menu && player[1]==='Graeme'
    return scoreLine(player,true,open)+(open?pair(b('Hide here'),b('Report','cream')):'')
  }).join('')
  return scoresPage(updated,tabs('Family')+'<section class="table">'+rows+'</section>'+
    '<p class="light">Tap a row to play as that player.</p>'+b(footer,'cream'))
}
function standings(hasScore) {
  const top = [[1,'Jade Orbit 031','DJ',236],[2,other,'Orbit',189],[2,'Amber Comet 063','Fox',189]]
  return scoresPage('World · Top 100',tabs('World')+
    '<section class="table">'+top.map(player=>scoreLine(player)).join('')+'</section>'+
    card(title('Your rank'),hasScore?publicRow:note('Your rank will appear after your first shared score.'),b('My public scores')))
}
const familyTabs = tabs('Family',['Device','Family'])
const pages = {
  access: [
    screen('Star Sling',game,card('<b>Show more players　◉ Off</b>','<div class="portrait">'+pic('Fox',118)+'</div>',
      go('▶ Play as Zavi'),'Change primary player',b('＋ Add a player'))+
      '<p class="light">Play offline. Scores stay here.</p>'+b('Device scores','cream')+b('Online options','cream')),
    screen('Online options','Age skipped',card(pic('Orbit'),title('Playing on this phone'),
      'Your players and scores stay here. Choose an age group before using online features.',
      go('Choose age group'),b('Keep playing offline'))),
    screen('Sharing','13 to 17 · This phone',card(title('Save to an account'),
      'Save players, pictures, scores, levels and Store items across phones.',pair(b('On'),go('Off ✓')),
      title('Allow public scores'),'Each saved player decides whether to share their scores.',pair(b('On'),go('Off ✓')),
      note('Changing permissions signs you out. Sign in again to use your saves.'),go('Save settings'))),
    screen('Family play','Under 13 · This phone',familyTabs+card(title('Comet Club'),
      'Choose a picture name to share. Names you type stay on this phone.',
      pair(b(pic('DJ',66)+'<br>DJ'),b(pic('Orbit',66)+'<br>Orbit')),
      go('Pick a picture name'),b('Family scores'),b('Play on this phone'))),
    screen('Scores','Signed in',tabs('World')+card(pic('Orbit'),title('Public scores are unavailable'),
      'You can still play as usual and check your Device and Family scores.',go('Try again'),b('Back'))),
    screen('Account','Signed out',card(pic(),title('Keep your progress'),
      'Save your players, scores and Store items. Recover them on a new phone with Google or a recovery key.',
      go('Create an account'),b('Recover my account'),b('Back')))
  ],
  saves: [
    screen('Account','Signed in',card(pic('DJ'),title('Set up your Star Sling saves'),
      'Choose which players to save. You can restore their scores, pictures, levels and Store items on a new phone.',
      go('Choose a player'),b('Try another login'),b('Maybe later'))),
    screen('Save Zavi?','Selected on this phone',card(local,saved,title('Same player?'),
      'A matching name doesn’t link players. Combine only if both saves are yours.',
      note('Keep level 5, best 134 and unlocked items from both saves. Kivo stays separate.'),
      go('Combine these saves'),b('Save as a separate player'),cancel)),
    screen('Save summary','Combine saves',card(row('Zavi','Level 5 · Best 134'),loadout(),
      'Keep all items from both collections, including Star Sling and Sunstrike.',go('Save Zavi to account'),cancel),'hub'),
    store(),
    screen('Your players','New phone',card(title('Restore both players?'),
      row('Zavi','Level 5 · Saved at 14:41',134),'Beacon Bay · Sunstrike · Smiles',second,
      'Sunset Clouds · Star Sling · Smiles',note('Restore saved pictures, scores, levels and all unlocked Store items. Changes still waiting to save won’t appear here.'),
      go('Restore all players'),cancel)),
    screen('Welcome back','This phone',card(ok('✓ Both players restored'),
      row('Zavi','Account · Level 5',134),second,row('Zavi','This phone only · Level 2',42,'Orbit'),
      'Choose a player to review gear and play.',go('Play as Zavi · Account'),b('Play as Kivo'),b('Play as Zavi · This phone')))
  ],
  control: [
    screen('Replace key','Identity verified',card(title('Save your new key'),
      '<div class="field">DEMO 7BXY 4RQM 2FKP<br>9VTA 6SWH 8ANR 3JKD</div>',b('Copy key'),
      'Keep a copy away from this phone. Anyone with this key can open your account.',
      note('Your old key will stop working. You’ll need to sign in again.'),
      '☑ I saved my new key',go('Replace recovery key'),cancel)),
    screen('Sign out','Star Sling',card(pic('Orbit'),title('Which devices?'),
      'Your saved players stay in your account. Sign in again to use them. Local players stay on each device.',
      note('Zavi has changes waiting to save. Save them before signing out to recover them elsewhere.'),
      go('Save first'),b('Sign out on this phone'),b('Sign out everywhere'),cancel)),
    screen('Delete player','Star Sling',card(row('Zavi','Account · Level 5',134),title('Delete Zavi forever?'),
      'Permanently delete Zavi’s saved progress, picture, collection and public score from every device.',
      note('Kivo and players saved only on this phone stay. Family names added separately stay on the board.'),
      danger('Verify & delete Zavi'),b('Keep Zavi'))),
    screen('Delete saves','Star Sling',card(pic('DJ'),title('Delete all saved players'),
      'Permanently erase Zavi and Kivo’s Star Sling saves, collections and public entries. All devices lose access to those saves.',
      note('You keep your account and can sign in again. Device-only players and separate Family names stay.'),
      danger('Verify & delete all saves'),cancel)),
    screen('Delete account','Identity verified',card(title('Delete account forever'),
      'Permanently erase all account data, including saved players, Store items and public scores. Every device will be signed out.',
      'Your recovery key and Google sign-in will no longer open this account. This can’t be undone.',
      note('Device-only players and separate Family names stay. Erasure may take up to 30 days.'),
      danger('Delete account forever'),b('Keep my account'))),
    screen('Lost access','Account help',card(pic('Orbit'),title('Need help deleting an account?'),
      'Open the support page to request a review. You’ll need to prove the account is yours.',
      note('A request number alone can’t open or delete an account. Never send your recovery key.'),
      go('Request deletion in browser'),b('Try signing in again'))),
    screen('Account deleted','Star Sling',card(pic(),ok('✓ Signed out everywhere'),
      'Your account, saved players and public scores are gone. You can still play with players saved only on this device.',
      'Family names added separately stay on the board. A member can remove them.',go('Back to Star Sling')))
  ],
  ranked: [
    screen('Sharing','Saved player',card(row('Zavi','Account · Level 5',134),title('Make my scores public'),
      pair(b('On'),go('Off ✓')),'Share your best score and rank with everyone using your player picture and a random name. Your own name stays private.',back)),
    screen('Sharing','Zavi',card(title('Make my scores public'),pic(),title(alias),
      'Everyone will see this automatic name, your player picture, your best shared score and your rank.',
      note('Only new turns we can check when you start count. Earlier scores and turns started offline stay private.'),
      go('Share my scores'),cancel)),
    hub(),
    screen('Choose a level',game,card(row('Zavi','Personal best',134),title('Start at level'),
      pair(go('1'),go('2'),go('3')),pair(go('4'),go('5')),'Play remembers your choice. You can change levels before your next turn.')+back),
    hub(2),
    hub(2,true)
  ],
  turns: [
    result('Score shared<br>Public best 92 · Rank #124'),
    result('Waiting to share<br>24 minutes left to retry'),
    result("Score saved. Couldn't share this turn."),
    result('Score saved. Sharing time expired.'),
    result('Score saved on this phone')
  ],
  scores: [
    today(),familyScores('Switch player'),familyScores('Main Menu'),familyScores('Switch player',true),standings(true)
  ],
  world: [
    standings(true),standings(false),
    screen('Player options','World scores',card(row(other,'Rank #2',189,'Orbit'),title('Report this player'),
      pair(b('Name'),go('Score ✓')),b('Send report'),title('Block this player?'),
      'Hide this player from your World scores. Everyone keeps their rank.',danger('Block player'),cancel)),
    screen('Blocked players','My public scores',card(ok('✓ Report sent'),row(other,'Blocked for Zavi','','Orbit'),
      'Only you see this list. Unblock this player to see their scores again.',b('Unblock player'),go('Back to World scores'))),
    screen('My public scores','Zavi',card(publicRow,
      'Your random name and player picture appear with your best score and rank.',
      b('Edit picture in player settings'),b('Change random name'),b('Blocked players'),danger('Stop sharing my scores'))),
    screen('Random name','My public scores',card(publicRow,title('Want a new name?'),
      'We’ll pick another random name for you. Your picture, score and rank will stay the same.',
      go('Give me another random name'),cancel)),
    screen('Random name','My public scores',card(publicRow,title('Name unchanged'),
      'We couldn’t get a new name right now. Your current name, score and rank are safe.',go('Try again'),b('Back'))),
    screen('Stop sharing','Zavi',card(publicRow,title('Stop sharing my scores'),
      'Your public name, picture, score and rank will disappear from World scores.',
      note('Your account, personal progress and Family scores stay saved.'),danger('Stop sharing my scores'),b('Keep sharing'))),
    screen('Stop sharing','Offline',card(pic(),title('Removal awaiting confirmation'),
      'We’ve stopped sending scores. Your entry may still be visible until you reconnect and we confirm removal.',
      note('Your personal progress is safe.'),back))
  ],
  board: [
    screen('Star Sling',hq,card(pic(),title('Play on this board'),go('Choose a local player'))+
      card(title('Join a family board'),'Ask any member for a one-use code.','<div class="field">K7MX 4R9T</div>',go('Check code'))),
    screen('Who’s playing?',hq,'<p class="light">Tap your row for Store & Play</p><div class="roster">'+
      ['Vexa','Kivo','Zavi','Tavi','Piko','Moki','Lumo','Nixi','Zuno','Bim'].map((name,i)=>{
        const best=[132,112,92,58,49,40,31,22,13,4][i]
        return row(name,'Level '+(1+Math.floor(best/30))+' · Best '+best,go('Open ›')+b('✎'),['Orbit','DJ','Fox'][i%3])
      }).join('')+'</div><footer>'+b('+ Add a nickname','cream')+b('Family scores','cream')+b('Manage board')+'</footer>','players'),
    hub(),result()
  ],
  family: [
    screen('Scores',hq,familyTabs+card(title('Comet Club'),row('Vexa','Level 5',132,'Orbit'),row('Kivo','Level 4',112,'DJ'),
      row('Zavi','Level 4',92),note('Selected · Zavi'),pair(b('Hide here'),b('Report')))+go('Choose a player')+b('Manage board')),
    screen('Settings','<span>← Back</span>',card(go('How to play'),b('Score sharing','cream'),b('Sound · On','cream'),b('Music · On','cream'))+
      card(title('Star Sling'),'Version 0.1.18')+b('Back to Family HQ','cream')),
    screen('Sharing',hq,card(title('Family sharing'),'Share nicknames, pictures and best scores with Comet Club.',
      pair(go('On ✓'),b('Off')),b('Board rules & privacy'))+
      card(title('Any member can'),b('Make a join code'),b('Hide or report a name'),b('Remove a name'),danger('Leave board')))
  ]
}
document.body.className = wall?'board':''
const [heading,...labels] = pack[key]
document.title += ' · '+heading
document.body.insertAdjacentHTML('beforeend',pages[key].map((body,i)=>{
  const n=i+1, decision=review[key]?.[n]
  return '<figure id="'+n+'">'+body+'<figcaption><a href="index.html#'+key+'">'+heading+'</a> · '+n+' · '+labels[i]+
    (decision?'<div>'+decision+'</div>':'')+'</figcaption></figure>'
}).join(''))
document.getElementById(location.hash.slice(1))?.scrollIntoView({inline:'center'})
