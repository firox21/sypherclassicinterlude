"""Puts the craftable cloaks and Cloak Fragments into the server data. Run once on a repository without them.
Usage: python3 -I build_cloaks_server.py <repo>"""
import sys, os, re, glob
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from cloaks_data import *
G = sys.argv[1] + '/dist/game/'
def rd(f): return open(G + f, encoding='utf8', newline='').read()
def wr(f, t): open(G + f, 'w', encoding='utf8', newline='').write(t)
def crlf(t): return t.replace('\r\n', '\n').replace('\n', '\r\n')
def before_end(f, add):
    t = rd(f); k = t.rindex('</list>'); assert '\r\n' in t; wr(f, t[:k].rstrip(' \t') + crlf(add) + t[k:])
def sets(d): return ''.join(f'\t\t<set name="{k}" val="{v}" />\n' for k, v in d.items())
def cloak_xml(i, name, icon, c, s, skills, rare):
    d = dict(icon=icon, default_action='EQUIP', bodypart='back', commissionItemType='CLOAK', immediate_effect='true', weight=0, material='CLOTH', crystal_type=c['grade'])
    d['is_sellable'] = 'false'  # no shop price, so it can't be given to a shop for nothing; trade and private stores work
    note = ('Masterwork. ' if rare else '') + ', '.join(lines(s)) + '.'
    sk = ''.join(f'\t\t\t<skill id="{a}" level="1" /> <!-- {b} -->\n' for a, b in skills)
    return f'\t<item id="{i}" name="{name}" type="Armor">\n\t\t<!-- {note} -->\n{sets(d)}\t\t<stats>\n\t\t\t<stat type="pDef">20</stat>\n\t\t</stats>\n\t\t<skills>\n{sk}\t\t</skills>\n\t</item>\n'
new_items = ''; done = {}
new_items += f'\t<item id="{FRAGMENT}" name="Cloak Fragment" type="EtcItem">\n\t\t<!-- Used to craft cloaks. Dropped by raid bosses of level 61 and higher and by all grand bosses. -->\n' + sets(dict(icon='SypherCloaks.part_s_cloak_fragment', etcitem_type='MATERIAL', immediate_effect='true', material='CLOTH', is_stackable='true', is_sellable='false', commissionItemType='OTHER_ITEM')) + '\t</item>\n'
for c in CLOAKS:
    new_items += f'\t<item id="{c["recipe"]}" name="Recipe: {c["name"]} ({CHANCE}%)" type="EtcItem">\n\t\t<!-- For Dwarves only. Requires Create Item - Skill Lv. {c["level"]}. The success rate is {CHANCE}%. -->\n' + sets(dict(icon='SypherCloaks.recipe_cloak', default_action='RECIPE', etcitem_type='RECIPE', immediate_effect='true', material='PAPER', weight=30, recipe_id=c['rid'], is_stackable='true', is_sellable='false', commissionItemType='RECIPE', handler='Recipes')) + '\t</item>\n'
icons = {}
for c in CLOAKS:
    for f in glob.glob(G + 'data/stats/items/*.xml'):
        t = open(f, encoding='utf8', newline='').read()
        for i, rare in ((c['item'], 0), (c['rare'], 1)):
            m = re.search(rf'\t<item id="{i}" name=.*?</item>\r\n', t, re.S)
            if not m: continue
            icons[c['key']] = icon = re.search(r'name="icon" val="([^"]+)"', m.group(0)).group(1)
            sk = [(c['p2' if rare else 'p1'], c['name'])] + ([(c['act'], ACTIVES[c['act']][0])] if rare and c['act'] else [])
            t = t[:m.start()] + crlf(cloak_xml(i, c['name'], icon, c, c['s2' if rare else 's1'], sk, rare)) + t[m.end():]
            open(f, 'w', encoding='utf8', newline='').write(t); done[i] = 1
for c in CLOAKS:
    icon = icons[c['key']]
    new_items += f'\t<item id="{c["found"]}" name="Foundation {c["name"]}" type="EtcItem">\n\t\t<!-- Rare {c["name"]} that requires a thorough varnishing. It can be varnished by the Blacksmith of Mammon. -->\n' + sets(dict(icon=icon, immediate_effect='true', material='CLOTH', weight=0, crystal_type=c['grade'], is_sellable='false', commissionItemType='CLOAK')) + '\t</item>\n'
for c in CLOAKS:
    if c['rare'] not in done:
        new_items += cloak_xml(c['rare'], c['name'], icons[c['key']], c, c['s2'], [(c['p2'], c['name'])] + ([(c['act'], ACTIVES[c['act']][0])] if c['act'] else []), 1); done[c['rare']] = 1
assert len(done) == 12
before_end('data/stats/items/55000-55099.xml', new_items)
# recipes
r = ''
for c in CLOAKS:
    r += f'\t<item id="{c["rid"]}" recipeId="{c["recipe"]}" name="mk_{c["key"]}_cloak" craftLevel="{c["level"]}" type="dwarven" successRate="{CHANCE}">\n\t\t<ingredient id="{c["recipe"]}" count="1" />\n'
    r += ''.join(f'\t\t<ingredient id="{i}" count="{n}" />\n' for i, n in c['mats'].items())
    r += f'\t\t<production id="{c["item"]}" count="1" />\n\t\t<productionRare id="{c["found"]}" count="1" rarity="{RARITY}" />\n\t\t<statUse name="MP" value="{c["mp"]}" />\n\t</item>\n'
t = rd('data/Recipes.xml'); r = crlf(r) if '\r\n' in t else r; k = t.rindex('</list>'); wr('data/Recipes.xml', t[:k] + r + t[k:])
# skills
def eff(name, **k):
    return f'\t\t\t<effect name="{name}" />\n' if not k else f'\t\t\t<effect name="{name}">\n' + ''.join(f'\t\t\t\t<{a}>{b}</{a}>\n' for a, b in k.items()) + '\t\t\t</effect>\n'
def passive(i, name, icon, s):
    e = eff('StatUp', amount=s['n'], stat=s['stats'])
    for side, v in (('Damage', s['pvpatk']), ('Defence', s['pvpdef'])):
        if v:
            for kind in ('PhysicalAttack', 'PhysicalSkill', 'MagicalSkill'): e += eff(f'Pvp{kind}{side}Bonus', amount=v, mode='PER')
    for n in ('MaxHp', 'MaxCp'): e += eff(n, amount=s['hp'], mode='DIFF')
    for k, n in (('matk', 'MagicalAttack'), ('cast', 'MagicalAttackSpeed'), ('patk', 'PhysicalAttack'), ('aspd', 'PhysicalAttackSpeed'), ('pdef', 'PhysicalDefence'), ('mdef', 'MagicalDefence'), ('heal', 'HealEffect')):
        if s.get(k): e += eff(n, amount=s[k], mode='PER')
    if s.get('speed'): e += eff('Speed', amount=s['speed'], mode='DIFF')
    if s.get('mreuse'): e += eff('Reuse', amount=-s['mreuse'], magicType=1)
    return f'\t<skill id="{i}" toLevel="1" name="{name}">\n\t\t<!-- {", ".join(lines(s))}. -->\n\t\t<icon>{icon}</icon>\n\t\t<operateType>P</operateType>\n\t\t<magicLevel>1</magicLevel>\n\t\t<magicCriticalRate>5</magicCriticalRate>\n\t\t<effects>\n{e}\t\t</effects>\n\t</skill>\n'
BLOCK = eff('DebuffBlock') + eff('ResistAbnormalByCategory', amount=-100, slot='DEBUFF')
EFFECTS = {
 55821: eff('DispelByCategory', slot='DEBUFF', rate=100, max=40) + BLOCK,
 55822: eff('MagicCriticalDamage', amount=25, mode='PER') + eff('MagicCriticalRate', amount=50, mode='PER'),
 55823: eff('CriticalDamage', amount=25, mode='PER') + eff('PhysicalSkillCriticalDamage', amount=25, mode='PER') + eff('CriticalRate', amount=50, mode='PER') + eff('PhysicalSkillCriticalRate', amount=50, mode='PER'),
 55824: eff('PhysicalDefence', amount=1000, mode='DIFF') + eff('MagicalDefence', amount=1000, mode='DIFF') + eff('Reuse', amount=-10, magicType=1) + eff('Reuse', amount=-10, magicType=0),
 55825: eff('DamageBlock', type='BLOCK_HP') + eff('DamageBlock', type='BLOCK_MP') + BLOCK,
}
def active(i):
    name, sec, look, text = ACTIVES[i]; icon = 'SypherSkillIcons.' + name.lower().replace("'", '').replace(' ', '_')
    vis = f'\t\t<abnormalVisualEffect>{look}</abnormalVisualEffect> <!-- In the client this number shows the animation in SypherEffects.u -->\n'
    return (f'\t<skill id="{i}" toLevel="1" name="{name}">\n\t\t<!-- {text} Fixed reuse time: 12 minutes. -->\n\t\t<icon>{icon}</icon>\n\t\t<operateType>A2</operateType>\n\t\t<targetType>SELF</targetType>\n\t\t<affectScope>PARTY</affectScope>\n\t\t<affectRange>{RANGE}</affectRange>\n'
     f'\t\t<abnormalLevel>1</abnormalLevel>\n\t\t<abnormalTime>{sec}</abnormalTime>\n\t\t<abnormalType>SIGEL_SHIELD</abnormalType> <!-- Used only by the five cloak skills: the newest one replaces the others -->\n{vis}\t\t<basicProperty>NONE</basicProperty>\n\t\t<effectPoint>1</effectPoint>\n\t\t<hitTime>1000</hitTime>\n\t\t<hitCancelTime>0</hitCancelTime>\n\t\t<isMagic>2</isMagic> <!-- Static Skill: nothing changes its casting and reuse time -->\n\t\t<magicLevel>1</magicLevel>\n\t\t<magicCriticalRate>5</magicCriticalRate>\n\t\t<reuseDelay>{REUSE * 1000}</reuseDelay>\n\t\t<staticReuse>true</staticReuse>\n\t\t<blockedInOlympiad>true</blockedInOlympiad>\n\t\t<effects>\n{EFFECTS[i]}\t\t</effects>\n\t</skill>\n')
body = ''
for c in CLOAKS: body += passive(c['p1'], c['name'], icons[c['key']], c['s1']) + passive(c['p2'], c['name'], icons[c['key']], c['s2'])
for i in ACTIVES: body += active(i)
wr('data/stats/skills/55800-55899.xml', crlf('<?xml version="1.0" encoding="UTF-8"?>\n<list xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance" xsi:noNamespaceSchemaLocation="../../xsd/skills.xsd">\n\t<!-- Craftable cloaks -->\n' + body + '</list>\n'))
# unsealing at the Blacksmith of Mammon, next to the armor of the same grade
for grade, files in (('A', ('31126010', '311262506')), ('S', ('31126006', '311262504'))):
    for f in files:
        x = ''.join(f'\t<item> <!-- Masterwork: Foundation {c["name"]} to Masterwork {c["name"]} -->\n\t\t<ingredient id="{c["found"]}" count="1" />\n\t\t<ingredient id="5575" count="{c["unseal"]}" /> <!-- Ancient Adena -->\n\t\t<production id="{c["rare"]}" count="1" />\n\t</item>\n' for c in CLOAKS if c['grade'] == grade)
        before_end(f'data/multisell/{f}.xml', x)
# drops: a group of their own at the end of every boss that has a drop list
n = {}
for f in glob.glob(G + 'data/stats/npcs/*.xml'):
    t = open(f, encoding='utf8', newline='').read()
    def one(m):
        b = m.group(0); lvl, kind = int(m.group(1)), m.group(2)
        if '</drop>' not in b or (kind == 'RaidBoss' and lvl < 61): return b
        lo, hi = (5, 15) if kind == 'GrandBoss' else (1, 1) if lvl <= 71 else (2, 2)
        n[(kind, lo)] = n.get((kind, lo), 0) + 1
        k = b.index('</drop>'); ind = re.search(r'[ \t]*$', b[:k]).group(0)
        assert b.count('</drop>') == 1
        return b[:k] + f'\t<group chance="{DROP}">\r\n{ind}\t\t<item id="{FRAGMENT}" min="{lo}" max="{hi}" chance="100" /> <!-- Cloak Fragment, 50% with VIP -->\r\n{ind}\t</group>\r\n{ind}' + b[k:]
    t2 = re.sub(r'<npc id="\d+" level="(\d+)" type="(RaidBoss|GrandBoss)".*?</npc>', one, t, flags=re.S)
    if t2 != t: open(f, 'w', encoding='utf8', newline='').write(t2)
print('bosses with Cloak Fragments:', n)
# rates: the raid drop rates (x3) must not change the fragments
t = rd('config/Rates.ini')
for k, v in (('DropAmountMultiplierByItemId', '57,10'), ('DropChanceMultiplierByItemId', '57,1')):
    assert t.count(f'{k} = {v}') == 1; t = t.replace(f'{k} = {v}', f'{k} = {v};{FRAGMENT},1')
wr('config/Rates.ini', t)
