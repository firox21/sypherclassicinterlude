package handlers.targethandlers.affectscope;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;
import java.util.function.Predicate;

import org.syphercore.gameserver.handler.AffectObjectHandler;
import org.syphercore.gameserver.handler.IAffectObjectHandler;
import org.syphercore.gameserver.handler.IAffectScopeHandler;
import org.syphercore.gameserver.model.CommandChannel;
import org.syphercore.gameserver.model.Party;
import org.syphercore.gameserver.model.World;
import org.syphercore.gameserver.model.WorldObject;
import org.syphercore.gameserver.model.actor.Creature;
import org.syphercore.gameserver.model.actor.Playable;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.skill.Skill;
import org.syphercore.gameserver.model.skill.targets.AffectScope;

/**
 * Dead command channel/party affect scope implementation.
 */
public class DeadUnion implements IAffectScopeHandler
{
	@Override
	public void forEachAffected(Creature creature, WorldObject target, Skill skill, Consumer<? super WorldObject> action)
	{
		final IAffectObjectHandler affectObject = AffectObjectHandler.getInstance().getHandler(skill.getAffectObject());
		final int affectRange = skill.getAffectRange();
		final int affectLimit = skill.getAffectLimit();
		
		if (target.isPlayable())
		{
			final Player player = target.asPlayer();
			final Party party = player.getParty();
			final CommandChannel commandChannel = party != null ? party.getCommandChannel() : null;
			
			// Create the target filter.
			final AtomicInteger affected = new AtomicInteger(0);
			final Predicate<Playable> filter = plbl ->
			{
				if ((affectLimit > 0) && (affected.get() >= affectLimit))
				{
					return false;
				}
				
				final Player p = plbl.asPlayer();
				if ((p == null) || !p.isDead())
				{
					return false;
				}
				
				if (p != player)
				{
					final Party targetParty = p.getParty();
					if ((party == null) || (targetParty == null))
					{
						return false;
					}
					
					if (party.getLeaderObjectId() != targetParty.getLeaderObjectId())
					{
						final CommandChannel targetCommandChannel = targetParty.getCommandChannel();
						if ((commandChannel == null) || (targetCommandChannel == null) || (commandChannel.getLeaderObjectId() != targetCommandChannel.getLeaderObjectId()))
						{
							return false;
						}
					}
				}
				
				if ((affectObject != null) && !affectObject.checkAffectedObject(creature, p))
				{
					return false;
				}
				
				affected.incrementAndGet();
				return true;
			};
			
			// Affect object of origin since it is skipped in the forEachVisibleObjectInRange method.
			if (filter.test(target.asPlayable()))
			{
				action.accept(target);
			}
			
			// Check and add targets.
			World.getInstance().forEachVisibleObjectInRange(target, Playable.class, affectRange, c ->
			{
				if (filter.test(c))
				{
					action.accept(c);
				}
			});
		}
	}
	
	@Override
	public Enum<AffectScope> getAffectScopeType()
	{
		return AffectScope.DEAD_UNION;
	}
}
