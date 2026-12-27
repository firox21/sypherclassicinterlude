package handlers.skillconditionhandlers;

import org.emrgcore.gameserver.model.StatSet;
import org.emrgcore.gameserver.model.WorldObject;
import org.emrgcore.gameserver.model.actor.Creature;
import org.emrgcore.gameserver.model.skill.ISkillCondition;
import org.emrgcore.gameserver.model.skill.Skill;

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
