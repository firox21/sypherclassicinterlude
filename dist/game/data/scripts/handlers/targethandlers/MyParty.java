package handlers.targethandlers;

import org.emrgcore.gameserver.handler.ITargetTypeHandler;
import org.emrgcore.gameserver.model.Party;
import org.emrgcore.gameserver.model.WorldObject;
import org.emrgcore.gameserver.model.actor.Creature;
import org.emrgcore.gameserver.model.skill.Skill;
import org.emrgcore.gameserver.model.skill.targets.TargetType;

/**
 * Something like target self, but party. Used in aura skills.
 */
public class MyParty implements ITargetTypeHandler
{
	@Override
	public Enum<TargetType> getTargetType()
	{
		return TargetType.MY_PARTY;
	}
	
	@Override
	public WorldObject getTarget(Creature creature, WorldObject selectedTarget, Skill skill, boolean forceUse, boolean dontMove, boolean sendMessage)
	{
		if ((selectedTarget != null) && selectedTarget.isPlayer() && (selectedTarget != creature))
		{
			final Party party = creature.getParty();
			final Party targetParty = selectedTarget.asPlayer().getParty();
			if ((party != null) && (targetParty != null) && (party.getLeaderObjectId() == targetParty.getLeaderObjectId()))
			{
				return selectedTarget;
			}
		}
		return creature;
	}
}
