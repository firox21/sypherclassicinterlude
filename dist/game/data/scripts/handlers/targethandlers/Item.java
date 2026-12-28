package handlers.targethandlers;

import org.syphercore.gameserver.handler.ITargetTypeHandler;
import org.syphercore.gameserver.model.WorldObject;
import org.syphercore.gameserver.model.actor.Creature;
import org.syphercore.gameserver.model.skill.Skill;
import org.syphercore.gameserver.model.skill.targets.TargetType;

/**
 * TODO: Target item.
 */
public class Item implements ITargetTypeHandler
{
	@Override
	public Enum<TargetType> getTargetType()
	{
		return TargetType.ITEM;
	}
	
	@Override
	public WorldObject getTarget(Creature creature, WorldObject selectedTarget, Skill skill, boolean forceUse, boolean dontMove, boolean sendMessage)
	{
		return (selectedTarget != null) && selectedTarget.isItem() ? selectedTarget : null;
	}
}
