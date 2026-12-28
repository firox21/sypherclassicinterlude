package handlers.targethandlers;

import org.syphercore.gameserver.handler.ITargetTypeHandler;
import org.syphercore.gameserver.instancemanager.MentorManager;
import org.syphercore.gameserver.model.Mentee;
import org.syphercore.gameserver.model.WorldObject;
import org.syphercore.gameserver.model.actor.Creature;
import org.syphercore.gameserver.model.skill.Skill;
import org.syphercore.gameserver.model.skill.targets.TargetType;

/**
 * Target my mentor.
 */
public class MyMentor implements ITargetTypeHandler
{
	@Override
	public Enum<TargetType> getTargetType()
	{
		return TargetType.MY_MENTOR;
	}
	
	@Override
	public WorldObject getTarget(Creature creature, WorldObject selectedTarget, Skill skill, boolean forceUse, boolean dontMove, boolean sendMessage)
	{
		if (creature.isPlayer())
		{
			final Mentee mentor = MentorManager.getInstance().getMentor(creature.getObjectId());
			if (mentor != null)
			{
				return mentor.getPlayer();
			}
		}
		return null;
	}
}
