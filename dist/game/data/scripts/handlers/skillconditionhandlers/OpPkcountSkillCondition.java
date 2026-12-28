package handlers.skillconditionhandlers;

import org.syphercore.gameserver.enums.SkillConditionAffectType;
import org.syphercore.gameserver.model.StatSet;
import org.syphercore.gameserver.model.WorldObject;
import org.syphercore.gameserver.model.actor.Creature;
import org.syphercore.gameserver.model.skill.ISkillCondition;
import org.syphercore.gameserver.model.skill.Skill;

public class OpPkcountSkillCondition implements ISkillCondition
{
	private final SkillConditionAffectType _affectType;
	
	public OpPkcountSkillCondition(StatSet params)
	{
		_affectType = params.getEnum("affectType", SkillConditionAffectType.class);
	}
	
	@Override
	public boolean canUse(Creature caster, Skill skill, WorldObject target)
	{
		switch (_affectType)
		{
			case CASTER:
			{
				return caster.isPlayer() && (caster.asPlayer().getPkKills() > 0);
			}
			case TARGET:
			{
				if ((target != null) && target.isPlayer())
				{
					return target.asPlayer().getPkKills() > 0;
				}
				break;
			}
		}
		return false;
	}
}
