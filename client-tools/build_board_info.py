import re,os
R='/home/user/sypherclassicinterlude/dist/game/data/';C=R+'html/CommunityBoard/Custom/'
def rd(p):return open(p,newline='').read().replace('\r\n','\n')
def wr(p,t):
    assert t.isascii(),p
    os.makedirs(os.path.dirname(p),exist_ok=True);open(p,'w',newline='').write(t.replace('\n','\r\n'))
def one(t,a,b):
    assert t.count(a)==1,(t.count(a),a);return t.replace(a,b)
B='back="L2UI_CT1.%s_Down" fore="L2UI_CT1.%s"'
info=['Server Rates','Quest Rates','Profession','Subclass','Noblesse','Olympiad','Enchant Rates','Augmentation Rates','Epic Jewels','Masterwork Items','Cloaks','Sypher Shirt','Autofarm','Visual Armorsets']
fn=lambda n:'info/'+n.lower().replace('-','').replace(' ','_')+'.html'
# info pages, in the style of the user's pictures: small gold title, line, gold headings, muted labels with white values
W=530
def fmt(x):
    if isinstance(x,tuple):return f'<font color="B09979">{x[0]}:</font> <font color="FFFFFF">{x[1]}</font>'
    return '<font color="FFFFFF">'+re.sub(r'\{(.+?)\}',r'</font><font color="LEVEL">\1</font><font color="FFFFFF">',x)+'</font>'
def row(x):return f'<tr>\n<td width=10></td>\n<td width={W-10}>{x}</td>\n</tr>\n'
def tab(r):return f'<table border=0 cellpadding=0 cellspacing=0 width={W}>\n{r}</table>\n'
def gap(n):return f'<table border=0 cellpadding=0 cellspacing=0 width={W}>\n<tr>\n<td height={n}></td>\n</tr>\n</table>\n'
def sec(t,*items):return tab(row(f'<font color="LEVEL">{t}:</font>'))+gap(3)+tab(row('<br1>'.join(map(fmt,items))))+gap(12)
def rates(t,items):
    return tab(row(f'<font color="LEVEL">{t}:</font>'))+gap(3)+tab(''.join(f'<tr>\n<td width=10></td>\n<td width=110><font color="FFFFFF">{a}:</font></td>\n<td width={W-120}><font color="B09979">{b}</font></td>\n</tr>\n' for a,b in items))+gap(12)
def page(n,*body):
    t='<html>\n<body>\n<table width=700>\n<tr>\n<td height=10></td>\n</tr>\n</table>\n<table width=20>\n<tr>\n<td valign=top>%navigation%</td>\n<td valign=top>\n'
    t+=tab(f'<tr>\n<td width={W} align=center><font color="LEVEL">{n}</font></td>\n</tr>\n')+gap(6)+f'<img src="L2UI.SquareGray" width={W} height=1>\n'+gap(10)+''.join(body)
    wr(C+fn(n),t+'</td>\n</tr>\n</table>\n</body>\n</html>\n')
page('Server Rates',
 sec('Monsters',('EXP and SP, level 1 - 70','x 10'),('EXP and SP, level 71 / 72 / 73','x 9.5 / x 9 / x 8.5'),('EXP and SP, level 74 / 75 / 76','x 7.5 / x 6 / x 5.5'),('EXP and SP, level 77 / 78 / 79 / 80','x 5 / x 4.5 / x 4 / x 3.5'),('Adena','x 10'),('Drop','x 3 (chance)'),('Spoil','x 3 (chance)'),('Herbs','x 1'),('Manor','x 1')),
 sec('Raid Bosses',('EXP and SP','same as monsters'),('Drop','x 3 (chance) and x 3 (amount)')),
 sec('Epic Bosses',('EXP and SP','same as monsters'),('Drop','x 1')),
 sec('Pets',('EXP','x 10'),('Sin Eater EXP','x 10')),
 sec('VIP',('EXP and SP','x 2'),('Adena, drop and spoil','x 1.2')))
page('Quest Rates',
 sec('General Information',('Global Quest Rate','x 1'),'The quests below give {more quest items and rewards}.'),
 sec('Quests x 3',*[(q,'x 3') for q in ["Halisha's Marks (3rd profession quest)",'The Finest Ingredients - Part 2','Supplier of Reagents','Into the Flames','Audience with the Land Dragon','An Arrogant Search','Last Imperial Prince']]),
 sec('Quests x 2',*[(q,'x 2') for q in ['Whisper of Dreams - Part 2','Hunt of the Golden Ram Mercenary Force','The Zero Hour',"An Ice Merchant's Dream",'Delicious Top Choice Meat','Yoke of the Past','In Search of Fragments of Dimension']]))
page('Profession',
 sec('General Information','You can change your 1st and 2nd profession at {Class Master Charlie}, in the towns and villages.','The window for it also opens by itself when you reach the level.'),
 sec('1st Profession',('Required Level','20'),('Price','free')),
 sec('2nd Profession',('Required Level','40'),('Price','free')),
 sec('3rd Profession',('Required Level','76'),('Quest','the Saga quest of your class'),("Halisha's Marks",'x 3')),
 sec('Quick Path',('Required Level','76'),('Required Item','Third Class Change (from the Sypher Shop)'),'It replaces the Saga quest.'))
page('Subclass',
 sec('General Information','You can have {up to 3 subclasses}. They start at level {40} and go up to level {80}.','You add and change them at the {village masters}.','Your main class and all your subclasses must be level 75 before you can add another one.'),
 sec('Standard Path',('Required Level','75'),('Required Quests',"Fate's Whisper and Mimir's Elixir")),
 sec('Quick Path',('Required Level','76'),('Required Item','Sub Class Quest (from the Sypher Shop)'),'It replaces both quests.'),
 sec('Noblesse','Noblesse characters add subclasses without the quests.'))
page('Noblesse',
 sec('General Information','You become a Noblesse with four quests. You must do them {on your subclass}.'),
 sec('Quests',*[(f'Possessor of a Precious Soul - Part {a}',f'subclass level {b}') for a,b in((1,50),(2,60),(3,65),(4,75))]),
 sec('Quick Path',('Required Level','76'),('Required Item','Noblesse Quest (from the Sypher Shop)'),'It takes you straight to the {Barakiel} step of Part 3.'),
 sec('Rewards','Noblesse status and the Noblesse Tiara','Entry to the Grand Olympiad','Noblesse skills and teleports','New subclasses without the quests'))
page('Olympiad',
 sec('General Information','Only players with {Noblesse} status and the 3rd profession can join, on their main class.','The matches take place {Monday to Friday, from 20:30 to 21:30} server time.','A match starts when 2 players have registered.'),
 sec('Olympiad Seasons','Each season runs for {one week}. The best player of each class becomes a {Hero}.','To become a Hero you need at least {10 matches} and 1 win in the season.'),
 sec('Olympiad Points',('At the start of a season','60 points'),('For a match','up to 10 points'),('To register','at least 1 point')),
 sec('Registration','Register at the Olympiad Manager. The registration closes at {21:10}.','You can play up to {15 matches per day}. A match lasts up to 5 minutes.','There is no enchant limit.'),
 sec('Rewards',('Each win','30 Noblesse Gate Pass')))
A=['100%','66.6%','33.3%','25%','20%','16.6%','14.2%','12.5%']
page('Enchant Rates',
 rates('Fighter Weapon',[('From +0 to +3','100%'),('From +3 to +15','70%'),('From +15 to +16','35%')]),
 rates('Mage Weapon',[('From +0 to +3','100%'),('From +3 to +15','40%'),('From +15 to +16','20%')]),
 rates('Armor (not full body) and Accessory',[('From +0 to +3','100%')]+[(f'From +{k+2} to +{k+3}',A[k]) for k in range(1,8)]),
 rates('Armor (full body)',[('From +0 to +4','100%')]+[(f'From +{k+3} to +{k+4}',A[k]) for k in range(1,7)]),
 sec('If it fails',('Normal scroll','the item breaks into crystals'),('Blessed scroll','the item stays and goes back to +0')))
page('Augmentation Rates',
 rates('Skill chance',[('Normal Life Stone','1%'),('Mid Life Stone','2.5%'),('High Life Stone','5%'),('Top Life Stone','10%')]),
 sec('General Information','The {grade} of the Life Stone sets the chance. Its level does not change it.','A skill can be active, passive or a chance skill. Without a skill you get only stats.','Augmented weapons cannot be traded.','Hero weapons and boss jewels cannot be augmented.'),
 sec('Price',('C grade weapon','20 Gemstone (D-grade)'),('B grade weapon','30 Gemstone (D-grade)'),('A grade weapon','20 Gemstone (C-grade)'),('S grade weapon','25 Gemstone (C-grade)')),
 sec('Removing an augmentation',('C grade weapon','95,000 - 210,000 Adena'),('B grade weapon','240,000 - 270,000 Adena'),('A grade weapon','330,000 - 420,000 Adena'),('S grade weapon','480,000 Adena')))
J=[('Ring of Queen Ant','Queen Ant','24h (+/- 4h)','Poison 30%, Hold 20%, Accuracy +2, Critical Damage +15%'),
('Ring of Core','Core','36h (+/- 4h)','Poison 20%, Accuracy +1'),
('Earring of Orfen','Orfen','36h (+/- 4h)','Bleed 20%, received heal +6%, INT +1'),
("Zaken's Earring",'Zaken','36h (+/- 4h)','Bleed 30%, Stun and Mental 20%, Vampiric 4%, received heal +10%'),
("Frintezza's Necklace",'Frintezza','48h (+/- 4h)','Poison and Bleed 25%, Stun, Sleep and Paralyze 15%, Reuse -5%, Reflect 4%'),
('Ring of Baium','Baium','96h (+/- 1h)','Poison 40%, Hold 30%, Accuracy +2, Atk. and Casting Spd. +4%, Critical Damage +15%'),
('Earring of Antharas','Antharas','168h (+/- 1h)','Bleed 40%, Stun and Mental 30%, Vampiric 4%, received heal +10%, MP cost -5%'),
('Necklace of Valakas','Valakas','168h (+/- 1h)','Sleep 40%, P. Atk. +4%, M. Atk. +8%, HP +445, Reuse -10%, Reflect 5%')]
page('Epic Jewels',
 sec('General Information','Every boss drops its jewel with a {100% chance}. Antharas and Valakas take turns.','Poison, Bleed and similar values raise your resistance and also your own chance with that effect.'),
 *[sec(n,('Boss',b),('Respawn',r),('Effect',e)) for n,b,r,e in J])
page('Masterwork Items',
 sec('General Information','When you craft a {B, A or S grade} weapon, armor or jewel, you can get a masterwork item instead.','It looks like the normal item, but it has an {extra bonus}.'),
 sec('Crafting',('Masterwork chance','5% for each successful craft'),('Recipes','the normal ones, 60% to 100%'),'A few B grade items and the Shining Bow have no masterwork version.'),
 sec('Bonus',('Weapons','for example more P. Atk., Accuracy or Critical Damage'),('Armor','for example more P. Def. and Max HP'),('Jewels','for example more Max MP or resistance')),
 sec('Good to know','Masterwork armor {counts for the normal armor set}.','Blacksmiths unseal masterwork armor and jewels at the normal price.','You can add a special ability to masterwork weapons, like to normal ones.'))
# blank pages: the user wants them without text
for n in('Cloaks','Autofarm'):
    wr(C+fn(n),'<html>\n<body>\n<table width=700>\n<tr>\n<td height=10></td>\n</tr>\n</table>\n<table width=20>\n<tr>\n<td valign=top>%navigation%</td>\n<td valign=top></td>\n</tr>\n</table>\n</body>\n</html>\n')

# the pictures are L2Sypher.ArmorSet0, 6, 8 and 10 in SysTextures/L2Sypher.utx (build_logos.py)
def cells(f):return '<tr>\n<td width=5></td>\n'+''.join(f'<td width=130 align=center>{f(*x)}</td>\n' for x in ((0,'Base','FFFFFF'),(6,'Silver','D2DCE6'),(8,'Blue','5A78FF'),(10,'Gold','FFAA1E')))+'<td width=5></td>\n</tr>\n'
page('Visual Armorsets',
 sec('General Information','Enchant your armor and show it to everyone! A {full armor set} glows in its own color','when all its pieces reach {+6}, {+8} or {+10}, so every player around you can see your progress.'),
 sec('How It Works','Wear {all the pieces of the same set}. Every normal armor set can glow.','The piece with the {lowest enchant} decides the color: one +5 piece keeps the set without a glow.','The glow is only visual. It does not change your stats.'),
 tab(cells(lambda n,c,h:f'<img src="L2Sypher.ArmorSet{n}" width=128 height=256>')+cells(lambda n,c,h:f'<font color="{h}">+{n} {c}</font>')))

# Sypher Shirt: numbers from build_shirt.py. Sold in the GM-Shop for Adena (user, 2026-12-28).
# The client counts neither wrapped lines nor the full height of a picture, so: pictures left of the text, lines broken by hand, one row per level.
def icon_row(i,*lines):return tab(f'<tr>\n<td width=10></td>\n<td width=44 valign=top><img src="{i}" width=32 height=32></td>\n<td width={W-54} valign=top>{"<br1>".join(map(fmt,lines))}</td>\n</tr>\n')+gap(20)
def levels(t,*items):
    return tab(row(f'<font color="LEVEL">{t}:</font>'))+gap(8)+tab(''.join(f'<tr>\n<td width=10></td>\n<td width=60><font color="FFFFFF">+{n}:</font></td>\n<td width={W-70}><font color="B09979">{x}</font></td>\n</tr>\n' for n,x in items))+gap(20)
page('Sypher Shirt',
 tab(row('<font color="LEVEL">General Information:</font>'))+gap(8),
 icon_row('BranchSys2.icon.7anni_shirt_i00','Sypher Shirt gives {special bonuses} when enchanted to {+4 or more}, up to {+10}.','You can buy it in the {GM-Shop} for Adena.'),
 icon_row('BranchSys2.icon.etc_scroll_of_enchant_shirt_i00','Only {Blessed Scroll: Enchant Sypher Shirt} works on it.','If the enchant fails, you keep the shirt, but it goes back to {+0}.','You can buy the scrolls in the {GM-Shop} for Adena.'),
 levels('Enchant Bonuses',(4,'Increases PvP Defense by 4% and CP by 500.'),(5,'Additionally increases PvP Defense by 1% and Speed by 5.'),(6,'Additionally increases PvP Defense by 1% and +1 MEN and CON.'),(7,'Additionally increases PvP Defense by 1% and +1 STR and INT.'),(8,'Additionally increases PvP Defense by 1% and +1 WIT and DEX.'),(9,'Additionally increases PvP Defense by 1% and +1 STR, INT, WIT, DEX, MEN and CON.'),(10,'Additionally increases PvP Defense by 1% and damage dealt in PvP by 10%.')),
 levels('Enchant Chances',('1 to +3','100%'),(4,'75%'),(5,'66%'),(6,'50%'),(7,'33%'),(8,'25%'),(9,'15%'),(10,'8%')))
