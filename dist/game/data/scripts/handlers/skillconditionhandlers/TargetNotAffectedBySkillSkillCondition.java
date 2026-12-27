package handlers.skillconditionhandlers;

import org.emrgcore.gameserver.model.StatSet;
import org.emrgcore.gameserver.model.WorldObject;
import org.emrgcore.gameserver.model.actor.Creature;
import org.emrgcore.gameserver.model.skill.BuffInfo;
import org.emrgcore.gameserver.model.skill.ISkillCondition;
import org.emrgcore.gameserver.model.skill.Skill;

public class TargetNotAffectedBySkillSkillCondition implements ISkillCondition
{
	private final int _skillId;
	private final int _skillLevel;
	
	public TargetNotAffectedBySkillSkillCondition(StatSet params)
	{
		_skillId = params.getInt("skillId", -1);
		_skillLevel = params.getInt("skillLevel", -1);
	}
	
	@Override
	public boolean canUse(Creature caster, Skill skill, WorldObject target)
	{
		if ((target == null) || !target.isCreature())
		{
			return false;
		}
		
		final BuffInfo buffInfo = target.asCreature().getEffectList().getBuffInfoBySkillId(_skillId);
		if (_skillLevel > 0)
		{
			return (buffInfo == null) || (buffInfo.getSkill().getLevel() < _skillLevel);
		}
		
		return buffInfo == null;
	}
}
