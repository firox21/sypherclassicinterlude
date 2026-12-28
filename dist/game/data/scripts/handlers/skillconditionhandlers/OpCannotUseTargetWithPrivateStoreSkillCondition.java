package handlers.skillconditionhandlers;

import org.syphercore.gameserver.model.StatSet;
import org.syphercore.gameserver.model.WorldObject;
import org.syphercore.gameserver.model.actor.Creature;
import org.syphercore.gameserver.model.skill.ISkillCondition;
import org.syphercore.gameserver.model.skill.Skill;

public class OpCannotUseTargetWithPrivateStoreSkillCondition implements ISkillCondition
{
	public OpCannotUseTargetWithPrivateStoreSkillCondition(StatSet params)
	{
	}
	
	@Override
	public boolean canUse(Creature caster, Skill skill, WorldObject target)
	{
		return (target == null) || !target.isPlayer() || !target.asPlayer().isInStoreMode();
	}
}
