package handlers.skillconditionhandlers;

import org.syphercore.gameserver.enums.SkillConditionCompanionType;
import org.syphercore.gameserver.model.StatSet;
import org.syphercore.gameserver.model.WorldObject;
import org.syphercore.gameserver.model.actor.Creature;
import org.syphercore.gameserver.model.skill.ISkillCondition;
import org.syphercore.gameserver.model.skill.Skill;

public class OpCompanionSkillCondition implements ISkillCondition
{
	private final SkillConditionCompanionType _type;
	
	public OpCompanionSkillCondition(StatSet params)
	{
		_type = params.getEnum("type", SkillConditionCompanionType.class);
	}
	
	@Override
	public boolean canUse(Creature caster, Skill skill, WorldObject target)
	{
		if (target != null)
		{
			switch (_type)
			{
				case PET:
				{
					return target.isPet();
				}
				case MY_SUMMON:
				{
					return target.isSummon() && (caster.getServitor(target.getObjectId()) != null);
				}
			}
		}
		return false;
	}
}
