package handlers.skillconditionhandlers;

import org.syphercore.gameserver.model.StatSet;
import org.syphercore.gameserver.model.WorldObject;
import org.syphercore.gameserver.model.actor.Creature;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.skill.ISkillCondition;
import org.syphercore.gameserver.model.skill.Skill;

public class OpSocialClassSkillCondition implements ISkillCondition
{
	private final int _socialClass;
	
	public OpSocialClassSkillCondition(StatSet params)
	{
		_socialClass = params.getInt("socialClass");
	}
	
	@Override
	public boolean canUse(Creature caster, Skill skill, WorldObject target)
	{
		final Player player = caster.asPlayer();
		if ((player == null) || (player.getClan() == null))
		{
			return false;
		}
		
		final boolean isClanLeader = player.isClanLeader();
		if ((_socialClass == -1) && !isClanLeader)
		{
			return false;
		}
		
		return isClanLeader || (player.getPledgeType() >= _socialClass);
	}
}
