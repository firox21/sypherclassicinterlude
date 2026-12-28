package handlers.targethandlers;

import org.syphercore.gameserver.handler.ITargetTypeHandler;
import org.syphercore.gameserver.model.WorldObject;
import org.syphercore.gameserver.model.actor.Creature;
import org.syphercore.gameserver.model.skill.Skill;
import org.syphercore.gameserver.model.skill.targets.TargetType;
import org.syphercore.gameserver.model.zone.ZoneId;
import org.syphercore.gameserver.network.SystemMessageId;

/**
 * Target yourself.
 */
public class Self implements ITargetTypeHandler
{
	@Override
	public Enum<TargetType> getTargetType()
	{
		return TargetType.SELF;
	}
	
	@Override
	public WorldObject getTarget(Creature creature, WorldObject selectedTarget, Skill skill, boolean forceUse, boolean dontMove, boolean sendMessage)
	{
		if (creature.isInsideZone(ZoneId.PEACE) && skill.isBad())
		{
			if (sendMessage)
			{
				creature.sendPacket(SystemMessageId.YOU_CANNOT_USE_SKILLS_THAT_MAY_HARM_OTHER_PLAYERS_IN_HERE);
			}
			return null;
		}
		return creature;
	}
}
