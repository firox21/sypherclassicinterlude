package handlers.targethandlers;

import org.emrgcore.gameserver.handler.ITargetTypeHandler;
import org.emrgcore.gameserver.model.WorldObject;
import org.emrgcore.gameserver.model.actor.Creature;
import org.emrgcore.gameserver.model.skill.Skill;
import org.emrgcore.gameserver.model.skill.targets.TargetType;

/**
 * TODO: Target while riding wyvern.
 */
public class WyvernTarget implements ITargetTypeHandler
{
	@Override
	public Enum<TargetType> getTargetType()
	{
		return TargetType.WYVERN_TARGET;
	}
	
	@Override
	public WorldObject getTarget(Creature creature, WorldObject selectedTarget, Skill skill, boolean forceUse, boolean dontMove, boolean sendMessage)
	{
		return null;
	}
}
