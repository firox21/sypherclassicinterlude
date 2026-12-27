package handlers.targethandlers;

import org.emrgcore.gameserver.handler.ITargetTypeHandler;
import org.emrgcore.gameserver.model.WorldObject;
import org.emrgcore.gameserver.model.actor.Creature;
import org.emrgcore.gameserver.model.skill.Skill;
import org.emrgcore.gameserver.model.skill.targets.TargetType;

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
