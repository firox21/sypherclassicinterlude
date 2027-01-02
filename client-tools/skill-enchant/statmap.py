from lxml import etree
# HF StatModify stat -> (effect of this server, extra parameters)
M={'pDef':'PhysicalDefence','pAtk':'PhysicalAttack','pAtkSpd':'PhysicalAttackSpeed','runSpd':'Speed','mDef':'MagicalDefence','mAtkSpd':'MagicalAttackSpeed','accCombat':'Accuracy','critRate':'CriticalRate','mAtk':'MagicalAttack','regMp':'MpRegen','rEvas':'PhysicalEvasion','blowRate':'FatalBlowRate','sDef':'ShieldDefence','maxCp':'MaxCp','debuffVuln':'ResistAbnormalByCategory','defCritRate':'DefenceCriticalRate','cancelVuln':'ResistDispelByCategory','critDmgAdd':'CriticalDamage','critDmg':'CriticalDamage','reflectDam':'DamageShield','maxMp':'MaxMp','pAtkRange':'PhysicalAttackRange','maxHp':'MaxHp','regHp':'HpRegen','healEffect':'HealEffect','defCritDamage':'DefenceCriticalDamage','magicSuccRes':'MagicalSuccessResistance','rShld':'ShieldDefenceRate','atkCountMax':'HitNumber','mCritRate':'MagicCriticalRate','mReuse':'Reuse','regCp':'CpRegen','mCritPower':'MagicCriticalDamage','pvpPhysDmg':'PvpPhysicalAttackDamageBonus','pvpPhysSkillsDmg':'PvpPhysicalSkillDamageBonus','transDamToPlayer':'TransferDamageToPlayer','transDam':'TransferDamageToSummon','manaCharge':'ManaCharge','absorbDam':'VampiricAttack','magicalMpConsumeRate':'MagicMpCost','physicalMpConsumeRate':'MagicMpCost','danceMpConsumeRate':'MagicMpCost'}
EXTRA={'magicalMpConsumeRate':{'magicType':'1'},'physicalMpConsumeRate':{'magicType':'0'},'danceMpConsumeRate':{'magicType':'3'}}
for el in ('fire','water','wind','earth','holy','dark'):
    M[el+'Res']='DefenceAttribute'; EXTRA[el+'Res']={'attribute':el.upper()}
    M[el+'Power']='AttackAttribute'; EXTRA[el+'Power']={'attribute':el.upper()}
def translate(hfskill, log):
    """StatModify -> the server's effect for that stat, in place (on a copy of the HF skill)."""
    import re
    for e in hfskill.iter('effect'):
        if e.get('name')!='HpDrain': continue
        # High Five: power = drained part (0.2), this server: percentage = 20
        for x in e.findall('power'):
            x.tag='percentage'
            for v in ([*x] or [x]):
                t=(v.text or '').strip()
                if t: v.text='{('+t[1:-1]+') * 100}' if t[0]=='{' else '%g'%(float(t)*100)
    for e in hfskill.iter('effect'):
        if e.get('name')!='StatModify': continue
        st=(e.findtext('stat') or '').strip()
        if st not in M:
            log['unmapped stat '+st]+=1; e.getparent().remove(e); continue
        e.set('name',M[st]); s=e.find('stat'); e.remove(s)
        for k,v in EXTRA.get(st,{}).items():
            x=e.find(k)
            if x is None: x=etree.SubElement(e,k); x.text=v
    for b in hfskill.iter('basicProperty'):
        for x in [b,*b.iter('value')]:
            if (x.text or '').strip() in ('CON','MEN'): x.text={'CON':'PHYSICAL','MEN':'MAGIC'}[x.text.strip()]
    return hfskill
