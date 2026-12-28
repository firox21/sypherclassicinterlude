package handlers.skillconditionhandlers;

import org.syphercore.gameserver.model.StatSet;
import org.syphercore.gameserver.model.WorldObject;
import org.syphercore.gameserver.model.actor.Creature;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.actor.instance.Chest;
import org.syphercore.gameserver.model.actor.instance.Monster;
import org.syphercore.gameserver.model.skill.ISkillCondition;
import org.syphercore.gameserver.model.skill.Skill;
import org.syphercore.gameserver.network.SystemMessageId;

public class ConDistrust implements ISkillCondition
{
	public ConDistrust(StatSet params)
	{
	}
	
	@Override
	public boolean canUse(Creature caster, Skill skill, WorldObject target)
	{
		final Player player = caster.asPlayer();
		final Creature effected = target.asCreature();
		
		if (player == null)
		{
			return false;
		}
		
		if (!(effected instanceof Monster) || (effected instanceof Chest) || effected.isRaid() || effected.isRaidMinion() || effected.isDead())
		{
			player.sendPacket(SystemMessageId.INVALID_TARGET);
			return false;
		}
		
		return true;
	}
}
