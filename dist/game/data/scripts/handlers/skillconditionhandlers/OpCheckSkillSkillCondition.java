package handlers.skillconditionhandlers;

import org.emrgcore.gameserver.enums.SkillConditionAffectType;
import org.emrgcore.gameserver.model.StatSet;
import org.emrgcore.gameserver.model.WorldObject;
import org.emrgcore.gameserver.model.actor.Creature;
import org.emrgcore.gameserver.model.skill.ISkillCondition;
import org.emrgcore.gameserver.model.skill.Skill;

public class OpCheckSkillSkillCondition implements ISkillCondition
{
	private final int _skillId;
	private final SkillConditionAffectType _affectType;
	
	public OpCheckSkillSkillCondition(StatSet params)
	{
		_skillId = params.getInt("skillId");
		_affectType = params.getEnum("affectType", SkillConditionAffectType.class);
	}
	
	@Override
	public boolean canUse(Creature caster, Skill skill, WorldObject target)
	{
		switch (_affectType)
		{
			case CASTER:
			{
				return caster.getSkillLevel(_skillId) > 0;
			}
			case TARGET:
			{
				if ((target != null) && !target.isPlayer())
				{
					return target.asPlayer().getSkillLevel(_skillId) > 0;
				}
				break;
			}
		}
		return false;
	}
}
