package handlers.skillconditionhandlers;

import org.syphercore.gameserver.model.StatSet;
import org.syphercore.gameserver.model.WorldObject;
import org.syphercore.gameserver.model.actor.Creature;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.skill.ISkillCondition;
import org.syphercore.gameserver.model.skill.Skill;

public class OpTargetMyPledgeAcademySkillCondition implements ISkillCondition
{
	public OpTargetMyPledgeAcademySkillCondition(StatSet params)
	{
	}
	
	@Override
	public boolean canUse(Creature caster, Skill skill, WorldObject target)
	{
		if ((caster.getClan() == null) || (target == null) || !target.isPlayer())
		{
			return false;
		}
		
		final Player targetPlayer = target.asPlayer();
		return targetPlayer.isAcademyMember() && (targetPlayer.getClan() == caster.getClan());
	}
}
