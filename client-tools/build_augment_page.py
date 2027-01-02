"""The Augmentation pages of the Community Board (info/augmentation*.html): overview with the stats, and the item skills
split into Active, Passive and Chance, as the Augment window splits them. The numbers come from data/stats/augmentation and
data/stats/skills: change them here too. Icons are in the client's SysTextures/SypherAugment.utx."""
import os, textwrap
HERE = os.path.dirname(os.path.abspath(__file__))
C = os.path.join(HERE, '..', 'dist/game/data/html/CommunityBoard/Custom/info/')
W = 530

def tab(rows): return f'<table border=0 cellpadding=0 cellspacing=0 width={W}>{rows}</table>\n'
def gap(n): return tab(f'<tr><td height={n}></td></tr>')
def white(t): return f'<font color="FFFFFF">{t}</font>'
def gold(t): return f'<font color="LEVEL">{t}</font>'
def text(*lines): return tab(f'<tr><td width=10></td><td width={W - 10}>' + '<br1>'.join(lines) + '</td></tr>')
def head(t): return text(gold(t + ':')) + gap(6)

PAGES = [('Info', 'augmentation.html'), ('Active', 'augmentation_active.html'), ('Passive', 'augmentation_passive.html'), ('Chance', 'augmentation_chance.html')]

def page(name, *body):
    buttons = ''.join(f'<td width=132 align=center><button value="{n}" action="bypass _bbstop;info/{f}" width=124 height=24 back="L2UI_CT1.Button_DF_Down" fore="L2UI_CT1.Button_DF"></td>' for n, f in PAGES)
    t = '<html><body>\n<table width=700><tr><td height=10></td></tr></table>\n<table width=20><tr><td valign=top>%navigation%</td><td valign=top>\n'
    t += tab(f'<tr><td width={W} align=center>{gold("Augmentation")}</td></tr>') + gap(6) + f'<img src="L2UI.SquareGray" width={W} height=1>\n' + gap(8)
    t += f'<table border=0 cellpadding=0 cellspacing=0 width=528><tr>{buttons}</tr></table>\n' + gap(10)
    t += ''.join(body) + '</td></tr></table>\n</body></html>\n'
    assert t.isascii() and len(t) < 16250 * 3 - 6000, (name, len(t))  # the menu is added to this; the board takes 48750
    open(C + name, 'w', newline='').write(t.replace('\n', '\r\n'))
    print(name, len(t))

def skills(title, rows):
    # One table per skill and a gap table after it: the client counts neither the picture height nor gap rows inside one table.
    out = ''
    for icon, name, desc in rows:
        out += tab(f'<tr><td width=10></td><td width=40 height=36 valign=top><img src="SypherAugment.{icon}" width=32 height=32></td>'
                   f'<td width=110 valign=top>{white(name)}</td><td width=370 valign=top><font color="B09979">' + '<br1>'.join(textwrap.wrap(desc, 58)) + '</font></td></tr>') + gap(12)
    return head(title) + out + gap(8)

# ---- overview ----
def pairs(rows, w=150):
    return tab(''.join(f'<tr><td width=10></td><td width={w}>{white(a)}</td><td width={W - 10 - w}><font color="B09979">{b}</font></td></tr>' for a, b in rows))

page('augmentation.html',
    head('General Information'),
    text(white('A Life Stone gives a weapon two bonuses. The first is always a stat.'),
         white('The second is another stat or, with some luck, an item skill.'),
         white('Skill and stat strength follow the ') + gold('level') + white(' of the Life Stone (46 - 76).'),
         white('Augmented weapons cannot be traded.'),
         white('Hero weapons and boss jewels cannot be augmented.')), gap(12),
    head('Skill chance by Life Stone grade'),
    pairs([('Normal:', '1%'), ('Mid-Grade:', '2.5%'), ('High-Grade:', '5%'), ('Top-Grade:', '10%')]), gap(6),
    text(white('Exchange in the GM-Shop, same level: 5 Normal = 1 Mid, 5 Mid = 1 High.'),
         white('Top-Grade Life Stones cannot be obtained by exchange.')), gap(12),
    head('Stats (one bonus, lowest to highest)'),
    pairs([('P. Atk.', '+3.3 to +24.2'), ('M. Atk.', '+3.8 to +28.3'), ('P. Def.', '+7.2 to +38.3'), ('M. Def.', '+5.3 to +30.8'),
           ('Accuracy', '+0.7 to +3'), ('Evasion', '+0.7 to +3'), ('Critical', '+8 to +32.7'), ('Max HP', '+17 to +156'),
           ('Max MP', '+8 to +115'), ('Max CP', '+25 to +215'), ('HP Regeneration', '+0.13 to +0.81'), ('MP Regeneration', '+0.07 to +0.40'),
           ('CP Regeneration', '+0.13 to +0.81'), ('STR, CON, INT or MEN', '+1')]), gap(6),
    text(white('One bonus can hold two stats, each at a lower value.')), gap(12),
    head('Price'),
    pairs([('C grade weapon:', '20 Gemstone (D-grade)'), ('B grade weapon:', '30 Gemstone (D-grade)'), ('A grade weapon:', '20 Gemstone (C-grade)'), ('S grade weapon:', '25 Gemstone (C-grade)')]), gap(12),
    head('Removing an augmentation'),
    pairs([('C grade weapon:', '95,000 - 210,000 Adena'), ('B grade weapon:', '240,000 - 270,000 Adena'), ('A grade weapon:', '330,000 - 420,000 Adena'), ('S grade weapon:', '480,000 Adena')]), gap(12))

# ---- active ----
BUFF = ' for 2 min. Reuse 5 min.'
elements = [('Prominence', 'fire', 'skill1230', 'skill1296', 'skill1171'), ('Hydro Blast', 'water', 'skill1235', 'skill1295', 'skill1174'),
            ('Hurricane', 'wind', 'skill1239', 'skill1176', 'skill1239'), ('Stone', 'earth', 'skill4282_new', 'skill4282_new', 'skill4282_new'),
            ('Solar Flare', 'holy', 'skill1265', 'skill1265', 'skill1265'), ('Shadow Flare', 'dark', 'skill1267', 'skill1267', 'skill1267'),
            ('Aura Flare', 'non-attribute', 'skill1231', 'skill1231', 'skill1231')]
attacks = [(e[2], e[0], f'Magic {e[1]} attack on one target. Power 61-110. Reuse 6 sec.') for e in elements]
attacks += [(e[3], e[0], f'Magic {e[1]} attack around the target. Power 31-55. Reuse 15 sec.') for e in elements]
attacks += [(e[4], e[0], f'Magic {e[1]} attack around you. Power 31-55. Reuse 15 sec.') for e in elements]
page('augmentation_active.html',
    skills('Recovery and support', [
        ('skill1011', 'Heal', 'Instantly restores HP. Power 308-552. Reuse 30 sec.'),
        ('skill1013', 'Recharge', "Restores the target's MP. Power 41-69. Reuse 30 sec."),
        ('skill1306', 'Ritual', 'Restores 264-473 CP. Reuse 5 min.'),
        ('skill1045', 'Blessed Body', 'Max HP +30 to +300' + BUFF),
        ('skill0121', 'Battle Roar', 'Max HP +3% and restores that HP' + BUFF),
        ('skill1048', 'Blessed Soul', 'Max MP +20 to +200' + BUFF),
        ('skill0440', 'Cheer', 'Max CP +30 to +300' + BUFF),
        ('skill1307', 'Prayer', 'HP recovery from magic +4-7%' + BUFF),
        ('skill1459', 'Heal Empower', 'Power of HP recovery magic +44 to +79' + BUFF),
        ('skill0285', 'Mana Gain', 'MP recovery from Recharge +25 to +41' + BUFF),
        ('skill1016', 'Resurrection', 'Resurrects a corpse, returns 0-70% of the lost XP. Reuse 5 min. Not in the Olympiad.'),
        ('skill1418', 'Celestial Shield', 'Invincible for 7 sec. Moving is allowed, other actions end it. Reuse 30 min.')]),
    skills('Buffs', [
        ('skill1068', 'Might', 'Increases P. Atk. by 4-10% temporarily.'),
        ('skill1059', 'Empower', 'Increases M. Atk. by 4-10% temporarily.'),
        ('skill1040', 'Shield', 'Increases P. Def. by 4-10% temporarily.'),
        ('skill1036', 'Magic Barrier', 'Increases M. Def. by 4-10% temporarily.'),
        ('skill0297', 'Duel Might', 'Increases PvP P. Atk. by 4-10% temporarily.'),
        ('skill0198', 'Agility', 'Evasion +1 to +4' + BUFF),
        ('skill1240', 'Guidance', 'Accuracy +1 to +4' + BUFF),
        ('skill1077', 'Focus', 'Critical Rate +5-20%' + BUFF),
        ('skill1303', 'Wild Magic', 'Increases critical rate of magic attacks by 20-50% temporarily.'),
        ('skill1268', 'Vampiric Rage', '30% chance to absorb 3-6% of the damage as HP (close attacks, no skills)' + BUFF),
        ('skill0086', 'Reflect Damage', 'Returns 10-20% of received damage for 5 min. Reuse 6 sec.'),
        ('skill0411', 'Stealth', 'Monsters do not attack first for 1 min, but P. Atk., defence, Accuracy and Evasion drop. Reuse 5 min.'),
        ('skill1397', 'Skill Clarity', 'MP use of physical skills -4-10% for 1 min. Reuse 5 min.'),
        ('skill1397', 'Spell Clarity', 'MP use of magic skills -10-20% for 1 min. Reuse 5 min.'),
        ('skill1397', 'Music Clarity', 'MP use of songs and dances -4-10% for 1 min. Reuse 5 min.'),
        ('skill1397', 'Clarity', 'MP use of all skills -4-10% for 1 min. Reuse 5 min.'),
        ('skill0349', 'Skill Refresh', 'Physical skill cooldown -15% for 1 min. Reuse 10 min.'),
        ('skill0349', 'Spell Refresh', 'Magic cooldown -15% for 1 min. Reuse 10 min.'),
        ('skill0349', 'Music Refresh', 'Song and dance cooldown -15% for 1 min. Reuse 10 min.'),
        ('skill0349', 'Refresh', 'Cooldown of all skills -15% for 1 min. Reuse 10 min.')]),
    skills('Attacks', attacks + [
        ('skill1147', 'Vampiric Touch', 'Dark attack, absorbs 40% as HP. Power 49-88. Reuse 5 min.'),
        ('skill1398', 'Mana Burn', "Burns the enemy's MP. Power 68-120. Reuse 5 min.")]),
    skills('Debuffs (a chance to land)', [
        ('skill0095', 'Slow', 'Speed -30% for 30 sec. Reuse 30 sec.'),
        ('skill1206', 'Winter', 'Atk. Spd. -23% for 30 sec. Reuse 30 sec.'),
        ('skill0092', 'Stun', 'Shock for 30 sec. Reuse 30 sec.'),
        ('skill1201', 'Hold', 'Holds the target in place for 30 sec. Reuse 30 sec.'),
        ('skill1069', 'Sleep', 'Sleep for 30 sec, ends on damage. Reuse 30 sec.'),
        ('skill1170', 'Paralyze', 'Paralysis for 15 sec. Reuse 30 sec.'),
        ('skill1540', 'Medusa', 'Petrifies the target for 30 sec. Reuse 30 sec.'),
        ('skill1169', 'Fear', 'The target flees for 10 sec. Reuse 30 sec.'),
        ('skill0129', 'Poison', 'Damage over time for 30 sec. Power 41-63. Reuse 30 sec.'),
        ('skill0096', 'Bleed', 'Damage over time for 20 sec. Power 44-67. Reuse 30 sec.'),
        ('skill1064', 'Silence', 'Blocks magic skills for 30 sec. Reuse 30 sec.'),
        ('skill1336', 'Doom', 'Blocks physical and magic skills for 30 sec. Reuse 30 sec.')]),
    skills('Other', [
        ('skill0028', 'Aggression', 'Makes the target attack you. Reuse 10 sec.'),
        ('skill0015', 'Charm', "Lowers the target's aggression toward you. Reuse 3 min."),
        ('skill0015', 'Peace', 'Calms the enemy (80% chance). Reuse 3 min.'),
        ('skill0011', 'Trick', 'The enemy loses its target (80% chance). Reuse 3 min.'),
        ('skill0027', 'Unlock', 'Opens a locked door. Uses Keys of a Thief. Reuse 5 min.'),
        ('skill1050', 'Return', 'Teleports you to town. Reuse 1 hour. Not in the Olympiad.'),
        ('skill1050', 'Quick Return', 'Teleports you to town. Reuse 1 hour. Not in the Olympiad.'),
        ('skill1255', 'Party Return', 'Teleports your party to town. Reuse 1 hour. Not in the Olympiad.')]))

# ---- passive ----
HIT = 'When hit, {}% chance: '
def own(c, t): return HIT.format(c) + t
page('augmentation_passive.html',
    skills('Always active', [
        ('skill1068', 'Might', 'Increases P. Atk. by 4-10% when equipped.'),
        ('skill1059', 'Empower', 'Increases M. Atk. by 4-10% when equipped.'),
        ('skill1040', 'Shield', 'Increases P. Def. by 4-10% when equipped.'),
        ('skill1036', 'Magic Barrier', 'Increases M. Def. by 4-10% when equipped.'),
        ('skill0297', 'Duel Might', 'Increases PvP P. Atk. by 4-10% when equipped.'),
        ('skill0198', 'Agility', 'Evasion +2.'),
        ('skill1240', 'Guidance', 'Accuracy +2.'),
        ('skill1077', 'Focus', 'Critical Rate +20%.'),
        ('skill1303', 'Wild Magic', 'Increases critical rate of magic attacks by 20-50% when equipped.'),
        ('skill1307', 'Prayer', 'HP recovery from magic +1%.'),
        ('skill0485', 'Heal Empower', 'Power of HP recovery magic +10 to +20.'),
        ('skill0285', 'Mana Gain', 'MP recovery from Recharge +1.'),
        ('skill0086', 'Reflect Damage', 'Returns 10-20% of received damage.'),
        ('skill0150', 'Weight Limit', 'Doubles the weight limit.'),
        ('skill1397', 'Skill Clarity', 'MP use of physical skills -4-10%.'),
        ('skill1397', 'Spell Clarity', 'MP use of magic skills -10-20%.'),
        ('skill1397', 'Music Clarity', 'MP use of songs and dances -4-10%.'),
        ('skill1397', 'Clarity', 'MP use of all skills -4-10%.')]))

# ---- chance ----
page('augmentation_chance.html',
    text(white('Skills that go off by chance. While you attack, they work on your target:'),
         white('physical hit ') + gold('1%') + white(', critical hit ') + gold('5%') + white(', magic attack ') + gold('2%') + white('. Reuse 30 sec.'),
         white('Every attack skill exists in all three kinds.'),
         white('Others go off when you are hit; their chance is on each line.')), gap(12),
    skills('While you attack', [
        ('skill0092', 'Stun', 'Shock for 10 sec.'),
        ('skill1201', 'Hold', 'Holds the target in place for 15 sec.'),
        ('skill1069', 'Sleep', 'Sleep for 15 sec.'),
        ('skill1170', 'Paralyze', 'Speed, Atk. Spd. and Casting Spd. -50% for 15 sec.'),
        ('skill1540', 'Medusa', 'Petrifies the target for 10 sec.'),
        ('skill1169', 'Fear', 'The target flees for 10 sec.'),
        ('skill1206', 'Winter', 'Atk. Spd. -23% for 15 sec.'),
        ('skill0129', 'Poison', 'Damage over time for 30 sec. Power 41-63.'),
        ('skill0096', 'Bleed', 'Damage over time for 20 sec. Power 44-67.'),
        ('skill1064', 'Silence', 'Blocks magic skills for 10 sec.'),
        ('skill1336', 'Doom', 'Blocks physical and magic skills for 10 sec.'),
        ('skill1398', 'Mana Burn', "Burns the target's MP. Power 49-88.")]),
    skills('Helps you when you are hit', [
        ('skill1011', 'Heal', own(2, 'restores HP, power 308-552.')),
        ('skill1306', 'Ritual', own(2, 'restores 264-473 CP.')),
        ('skill1013', 'Recharge', own(1, 'restores MP, power 33-55.')),
        ('skill1045', 'Blessed Body', own(1, 'Max HP +24 to +240 for 1 min.')),
        ('skill1048', 'Blessed Soul', own(1, 'Max MP +16 to +160 for 1 min.')),
        ('skill0440', 'Cheer', own(2, 'Max CP +24 to +240 for 1 min.')),
        ('skill1307', 'Prayer', own(1, 'HP recovery from magic +4-7% for 1 min.')),
        ('skill0285', 'Mana Gain', own(1, 'MP recovery from Recharge +1 for 1 min.')),
        ('skill1068', 'Might', 'Temporarily increases P. Atk. by 6-15% when under attack.'),
        ('skill1059', 'Empower', 'Temporarily increases PvP M. Atk. by 6-15% when under attack.'),
        ('skill0297', 'Duel Might', 'Temporarily increases PvP P. Atk. by 6-15% when under attack.'),
        ('skill1040', 'Shield', 'Temporarily increases P. Def. by 6-15% when under attack.'),
        ('skill1036', 'Magic Barrier', 'Temporarily increases M. Def. by 6-15% when under attack.'),
        ('skill0198', 'Agility', own(1, 'Evasion +1 to +4 for 1 min.')),
        ('skill1240', 'Guidance', own(1, 'Accuracy +1 to +4 for 1 min.')),
        ('skill1077', 'Focus', own(1, 'Critical Rate +5-20% for 1 min.')),
        ('skill1303', 'Wild Magic', 'Temporarily increases critical rate of magic attacks by 20-50% when under attack (1% chance, 1 min).')]),
    skills('Hurts the attacker when you are hit', [
        ('skill0485', 'Duel Weakness', own(1, "attacker's PvP P. Atk. -5% for 1 min.")),
        ('skill0015', 'Charm', own(1, "lowers the attacker's aggression.")),
        ('skill0095', 'Slow', own(2, 'Speed -30% for 15 sec.')),
        ('skill1206', 'Winter', own(4, 'Atk. Spd. -23% for 15 sec.')),
        ('skill0092', 'Stun', own(4, 'shock for 10 sec.')),
        ('skill1201', 'Hold', own(4, 'hold for 15 sec.')),
        ('skill1069', 'Sleep', own(4, 'sleep for 15 sec.')),
        ('skill1170', 'Paralyze', own(4, 'paralysis for 10 sec.')),
        ('skill1540', 'Medusa', own(4, 'petrification for 10 sec.')),
        ('skill1169', 'Fear', own(4, 'the attacker flees for 10 sec.')),
        ('skill0129', 'Poison', own(4, 'poison for 30 sec, power 41-63.')),
        ('skill0096', 'Bleed', own(4, 'bleed for 20 sec, power 44-67.')),
        ('skill1064', 'Silence', own(4, 'blocks magic skills for 10 sec.')),
        ('skill1336', 'Doom', own(4, 'blocks all skills for 10 sec.'))]))
