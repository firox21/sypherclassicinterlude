package handlers.effecthandlers;

import java.util.ArrayList;
import java.util.List;

import org.syphercore.commons.util.Rnd;
import org.syphercore.gameserver.model.StatSet;
import org.syphercore.gameserver.model.World;
import org.syphercore.gameserver.model.actor.Attackable;
import org.syphercore.gameserver.model.actor.Creature;
import org.syphercore.gameserver.model.effects.AbstractEffect;
import org.syphercore.gameserver.model.item.instance.Item;
import org.syphercore.gameserver.model.skill.Skill;
import org.syphercore.gameserver.model.stats.Formulas;

/**
 * Randomize Hate effect implementation.
 */
public class RandomizeHate extends AbstractEffect
{
	private final int _chance;
	
	public RandomizeHate(StatSet params)
	{
		_chance = params.getInt("chance", 100);
	}
	
	@Override
	public boolean calcSuccess(Creature effector, Creature effected, Skill skill)
	{
		return Formulas.calcProbability(_chance, effector, effected, skill);
	}
	
	@Override
	public boolean isInstant()
	{
		return true;
	}
	
	@Override
	public void instant(Creature effector, Creature effected, Skill skill, Item item)
	{
		if ((effected == effector) || !effected.isAttackable())
		{
			return;
		}
		
		final Attackable effectedMob = effected.asAttackable();
		final List<Creature> targetList = new ArrayList<>();
		World.getInstance().forEachVisibleObject(effected, Creature.class, cha ->
		{
			if ((cha != effectedMob) && (cha != effector))
			{
				// Aggro cannot be transfered to a mob of the same faction.
				// if (cha.isAttackable() && cha.asAttackable().isInMyClan(effectedMob))
				// {
				// return;
				// }
				
				targetList.add(cha);
			}
		});
		// if there is no target, exit function
		if (targetList.isEmpty())
		{
			return;
		}
		
		// Choosing randomly a new target
		final Creature target = targetList.get(Rnd.get(targetList.size()));
		final long hate = effectedMob.getHating(effector);
		effectedMob.stopHating(effector);
		effectedMob.addDamageHate(target, 0, hate);
	}
}