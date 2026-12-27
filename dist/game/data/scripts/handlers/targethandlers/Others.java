package handlers.targethandlers;

import org.emrgcore.gameserver.handler.ITargetTypeHandler;
import org.emrgcore.gameserver.model.WorldObject;
import org.emrgcore.gameserver.model.actor.Creature;
import org.emrgcore.gameserver.model.skill.Skill;
import org.emrgcore.gameserver.model.skill.targets.TargetType;
import org.emrgcore.gameserver.network.SystemMessageId;

/**
 * Target other things (skills with this target type appear to be disabled).
 */
public class Others implements ITargetTypeHandler
{
	@Override
	public Enum<TargetType> getTargetType()
	{
		return TargetType.OTHERS;
	}
	
	@Override
	public WorldObject getTarget(Creature creature, WorldObject selectedTarget, Skill skill, boolean forceUse, boolean dontMove, boolean sendMessage)
	{
		if (selectedTarget == creature)
		{
			creature.sendPacket(SystemMessageId.YOU_CANNOT_USE_THIS_ON_YOURSELF);
			return null;
		}
		return selectedTarget;
	}
}
