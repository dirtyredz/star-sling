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
const alias = 'Sunny Comet #47', other = 'Neon Nova #82'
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
function hub(first=false) {
  const gear = ['Beacon Bay','Sunstrike','Smiles'].map((name,t)=>
    `<div class="loadout">${art(t,t===1?1:0)}<div>✓ ${['Backgrounds','Launchers','Balloons'][t]}<br><b>${name}</b></div></div>`).join('')
  return screen('Star Sling',wall?hq:game,
    card(row('Zavi',wall?'Comet Club':alias),gear,b('Open Store','ok'))+
    (wall?'':tabs('Ranked',['Local','Ranked'])+note(first?'Level 1 · No World score yet':'Level 2 · Verified best 68'))+
    b('▶ Play','gold play')+(first?'':b('Change level','cream'))+b('Switch player','cream'),'hub')
}
function result(status,info,score=92) {
  return screen('Game complete!',wall?hq:game,
    card(pic(),title('Zavi’s score'),'<strong>★ '+score+' ★</strong><p>Total balloons popped</p>',
      wall?'★ New personal best! ★<br>Your best　92<br>Family rank　#3':'Your best　134<br>Device rank　#1',
      wall?ok('Shared with Comet Club'):note('<b>'+status+'</b><br>'+info,status==='Verified'?'ok':''))+
    go('Play again')+b(wall?'Family scores':status==='Local only'?'Device scores':'World scores','cream')+back,'result')
}
const words = pair(b('‹ Sunny ›'),b('‹ Comet ›'))+b('Roll new words')
const publicRow = row(alias,'Rank #124 · Verified best',92)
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
      title('Allow World play'),'Players still need to join before anyone can see their World scores.',pair(b('On'),go('Off ✓')),
      note('Changing permissions signs you out. Sign in again to use your saves.'),go('Save settings'))),
    screen('Family play','Under 13 · This phone',familyTabs+card(title('Comet Club'),
      'Choose a picture name to share. Names you type stay on this phone.',
      pair(b(pic('DJ',66)+'<br>DJ'),b(pic('Orbit',66)+'<br>Orbit')),
      go('Pick a picture name'),b('Family scores'),b('Play on this phone'))),
    screen('Scores','Signed in',tabs('World')+card(pic('Orbit'),title('World is unavailable'),
      'You can still play here or check your Family scores. Local turns won’t count toward World.',
      go('Play locally'),b('Family scores'),b('Try again')))
  ],
  saves: [
    screen('Add this game?','Account found',card(pic('DJ'),title('You use this account in Math Hyperdrive.'),
      'There are no Star Sling players saved here yet. Add Star Sling to use the same login.',
      note('Your games keep separate players and scores. You choose who to save next.'),
      go('Add Star Sling'),b('Try another login'),cancel)),
    screen('Save Zavi?','Selected on this phone',card(local,saved,title('Same player?'),
      'A matching name doesn’t link players. Combine only if both saves are yours.',
      note('Keep level 5, best 134 and unlocked items from both saves. Kivo stays separate.'),
      go('Combine these saves'),b('Save as a separate player'),cancel)),
    screen('Pick a picture','Zavi · Combine saves',card(title('Which picture should stay?'),
      pair(b(pic()+'<br>Phone ✓','gold'),b(pic('Orbit')+'<br>Account')),
      'This picture will appear on your other phones too.',title('Gear to use'),
      pair(go('Sunstrike ✓'),b('Star Sling')),'Both launchers stay unlocked.',go('Save Zavi to account'),cancel)),
    store(),
    screen('Your players','New phone',card(title('Restore both players?'),
      row('Zavi','Level 5 · Saved at 14:41',134),'Beacon Bay · Sunstrike · Smiles',second,
      'Sunset Clouds · Star Sling · Smiles',note('Restore saved pictures, scores, levels and all unlocked Store items. Changes still waiting to save won’t appear here.'),
      go('Restore all players'),cancel)),
    screen('Welcome back','This phone',card(ok('✓ Both players restored'),
      row('Zavi','Account · Level 5',134),second,row('Zavi','This phone only · Level 2',42,'Orbit'),
      'Your local Zavi is still separate.',go('Play as Zavi · Account'),b('Play as Kivo'),b('Play as Zavi · This phone')))
  ],
  control: [
    screen('Replace key','Identity verified',card(title('Save your new key'),
      '<div class="field">DEMO 7BXY 4RQM 2FKP<br>9VTA 6SWH 8ANR 3JKD</div>',b('Copy key'),
      'Keep a copy away from this phone. Anyone with this key can open your account.',
      note('Your old key stops working in every linked game when you confirm.'),
      '☑ I saved my new key',go('Replace recovery key'),cancel)),
    screen('Sign out','Star Sling',card(pic('Orbit'),title('Which devices?'),
      'Your saved players stay in your account. Sign in again to use them. Local players stay on each device.',
      note('Zavi has changes waiting to save. Save them before signing out to recover them elsewhere.'),
      go('Save first'),b('Sign out on this phone'),b('Sign out everywhere'),cancel)),
    screen('Delete player','Star Sling',card(row('Zavi','Account · Level 5',134),title('Delete Zavi forever?'),
      'Remove Zavi’s saves, picture, levels, Store items and linked Family and World entries on every device.',
      note('Kivo, local players, other board members and other games stay.'),
      danger('Verify & delete Zavi'),b('Keep Zavi'))),
    screen('Remove game','Shared account',card(pic('DJ'),title('Remove Star Sling?'),
      'Delete Zavi and Kivo, their saved progress, Store items and linked scores from Star Sling on all devices.',
      note('Your login and Math Hyperdrive saves stay. Local players and other Family members stay too.'),
      danger('Verify & remove Star Sling'),cancel)),
    screen('Delete account','All games · Identity verified',card(title('Delete everything saved?'),
      row('Star Sling','Zavi and Kivo'),row('Math Hyperdrive','Vexa','','DJ'),
      'Sign out every device. Delete all saved players, items and linked scores across both games. This can’t be undone.',
      note('Local players and other members stay. Removal from active systems may take up to 30 days.'),
      danger('Delete account forever'),b('Keep my account'))),
    screen('Lost access','Account help',card(pic('Orbit'),title('Need help deleting an account?'),
      'Open the support page to request a review. You’ll need to prove the account is yours.',
      note('A request number alone can’t open or delete an account. Never send your recovery key.'),
      go('Request deletion in browser'),b('Try signing in again'))),
    screen('All done','Deletion complete',card(pic(),ok('✓ Shared account deleted'),
      'You’re signed out on every device. Your saved players and linked entries in both games are gone.',
      'Local players and the shared Family board are still here.',go('Play locally')))
  ],
  ranked: [
    screen('Join World','World play allowed',card(title('Choose a saved player'),
      row('Zavi','Level 5 · Saved at 14:41',134),second,
      'World counts new ranked turns only. Your personal best stays separate.',
      go('Join as Zavi'),b('Join as Kivo'),b('Maybe later'))),
    screen('World name','Zavi · Public preview',card(pic(),title(alias),words,
      'Only this name, picture, verified best and rank will be public. Your private name stays off World.',
      note('I agree to share these details. I can leave World at any time.'),go('Agree & join World'),cancel)),
    hub(true),
    screen('Choose a level',game,card(title('Zavi'),note('Ranked · Verified best 68'),
      pair(go('1'),go('2'),go('3')),'Level 4 opens at 90 verified pops. Your local level 5 is separate.')+back),
    hub(),
    screen('You’re offline','Ranked · Level 2',card(pic(),title('Play locally instead?'),
      'We couldn’t start a ranked turn. Reconnect to try again or use your local level.',
      note('Local level 5 · Best 134<br>This turn won’t count toward World.'),go('Try ranked again'),b('Play locally'),back))
  ],
  turns: [
    result('Verified','World best 92 · Rank #124<br>Level 4 is open for ranked turns.'),
    result('Waiting for World','We’ll retry when online for up to 30 minutes. World best 68 · Level 3.'),
    result('Score rejected','World didn’t accept this turn. We won’t send it again. World best 68 · Level 3.'),
    result('Time ran out','World didn’t verify this turn in 30 minutes. This turn stays local. World best 68 · Level 3.'),
    result('Local only','You started offline. This score won’t go to World. Play again starts a local turn.',112)
  ],
  world: [
    screen('Scores','Top 100',tabs('World')+card(row('Lunar Kite #16','Rank #1',236,'DJ'),
      row(other,'Rank #2',189,'Orbit'),row('Amber Sky #31','Rank #2',189),b('Player options'))+
      card(title('Your rank'),publicRow,go('Play ranked'),b('My World entry'))),
    screen('Player options','World scores',card(row(other,'Rank #2',189,'Orbit'),title('Report this player'),
      pair(b('Name'),go('Score ✓')),b('Send report'),title('Block this player?'),
      'Hide this player from your World scores. Everyone keeps their rank.',danger('Block player'),cancel)),
    screen('Blocked players','My World entry',card(ok('✓ Report sent'),row(other,'Blocked for Zavi','','Orbit'),
      'Only you see this list. Unblock this player to see their scores again.',b('Unblock player'),go('Back to World scores'))),
    screen('My entry','World scores',card(pic(),publicRow,go('Change World name'),b('Blocked players'),danger('Leave World'))),
    screen('Change name','Public preview',card(pic(),title('Bright Kite #26'),pair(b('‹ Bright ›'),b('‹ Kite ›')),
      b('Roll new words'),'Replace Sunny Comet #47 on World scores?',ok('Keep your verified best of 92 and rank #124.'),go('Use this name'),cancel)),
    screen('Name taken','World name',card(pic(),title('Bright Kite #26'),'Someone already uses that name. Roll again to get another one.',
      note('You’re still Sunny Comet #47. Your best and rank haven’t changed.'),go('Roll new words'),cancel)),
    screen('Leave World?','My entry',card(publicRow,'Your picture, World name, score and rank will disappear from public scores.',
      note('Your account, personal progress and Family scores stay.'),danger('Confirm & leave World'),b('Keep competing')))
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
      card(title('Star Sling'),'Version 0.1.18',go('Check for updates'))+b('Back to Family HQ','cream')),
    screen('Sharing',hq,card(title('Family sharing'),'Share nicknames, pictures and best scores with Comet Club.',
      pair(go('On ✓'),b('Off')),b('Board rules & privacy'))+
      card(title('Any member can'),b('Make a join code'),b('Hide or report a name'),b('Remove a name'),danger('Leave board')))
  ]
}
document.body.className = wall?'board':''
document.body.insertAdjacentHTML('beforeend',pages[key].join(''))
if (location.hash) document.querySelectorAll('article')[Number(location.hash.slice(1))-1].scrollIntoView()
