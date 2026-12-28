package handlers.targethandlers.affectscope;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;
import java.util.function.Predicate;

import org.syphercore.gameserver.geoengine.GeoEngine;
import org.syphercore.gameserver.handler.AffectObjectHandler;
import org.syphercore.gameserver.handler.IAffectObjectHandler;
import org.syphercore.gameserver.handler.IAffectScopeHandler;
import org.syphercore.gameserver.model.Location;
import org.syphercore.gameserver.model.World;
import org.syphercore.gameserver.model.WorldObject;
import org.syphercore.gameserver.model.actor.Creature;
import org.syphercore.gameserver.model.skill.Skill;
import org.syphercore.gameserver.model.skill.targets.AffectScope;
import org.syphercore.gameserver.model.skill.targets.TargetType;

/**
 * Range affect scope implementation. Gathers objects in area of target origin (including origin itself).
 */
public class Range implements IAffectScopeHandler
{
	@Override
	public void forEachAffected(Creature creature, WorldObject target, Skill skill, Consumer<? super WorldObject> action)
	{
		final IAffectObjectHandler affectObject = AffectObjectHandler.getInstance().getHandler(skill.getAffectObject());
		final int affectRange = skill.getAffectRange();
		final int affectLimit = skill.getAffectLimit();
		
		// Target checks.
		final TargetType targetType = skill.getTargetType();
		final AtomicInteger affected = new AtomicInteger(0);
		final Predicate<Creature> filter = c ->
		{
			if ((affectLimit > 0) && (affected.get() >= affectLimit))
			{
				return false;
			}
			if (c.isDead() && (targetType != TargetType.NPC_BODY) && (targetType != TargetType.PC_BODY))
			{
				return false;
			}
			if ((target != c) && c.isPlayer() && !skill.isBad() && creature.isMonster()) // Fixe for area buff of raid bosse test
			{
				return false;
			}
			if ((c == creature) && (target != creature)) // Range skills appear to not affect you unless you are the main target.
			{
				return false;
			}
			if ((c != target) && (affectObject != null) && !affectObject.checkAffectedObject(creature, c))
			{
				return false;
			}
			if (!GeoEngine.getInstance().canSeeTarget(target, c))
			{
				return false;
			}
			
			affected.incrementAndGet();
			return true;
		};
		
		// Check and add targets.
		if (targetType == TargetType.GROUND)
		{
			if (creature.isPlayable())
			{
				final Location worldPosition = creature.asPlayer().getCurrentSkillWorldPosition();
				if (worldPosition != null)
				{
					World.getInstance().forEachVisibleObjectInRange(creature, Creature.class, (int) (affectRange + creature.calculateDistance2D(worldPosition)), c ->
					{
						if (!c.isInsideRadius3D(worldPosition, affectRange))
						{
							return;
						}
						if (filter.test(c))
						{
							action.accept(c);
						}
					});
				}
			}
		}
		else
		{
			// Add object of origin since it is skipped in the forEachVisibleObjectInRange method.
			if (target.isCreature() && filter.test(target.asCreature()))
			{
				action.accept(target);
			}
			
			World.getInstance().forEachVisibleObjectInRange(target, Creature.class, affectRange, c ->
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
		return AffectScope.RANGE;
	}
}
