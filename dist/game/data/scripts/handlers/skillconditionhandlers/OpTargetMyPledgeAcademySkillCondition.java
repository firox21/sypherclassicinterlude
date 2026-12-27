package handlers.skillconditionhandlers;

import org.emrgcore.gameserver.model.StatSet;
import org.emrgcore.gameserver.model.WorldObject;
import org.emrgcore.gameserver.model.actor.Creature;
import org.emrgcore.gameserver.model.actor.Player;
import org.emrgcore.gameserver.model.skill.ISkillCondition;
import org.emrgcore.gameserver.model.skill.Skill;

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
