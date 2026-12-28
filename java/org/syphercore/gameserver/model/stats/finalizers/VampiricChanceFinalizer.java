package org.syphercore.gameserver.model.stats.finalizers;

import java.util.OptionalDouble;

import org.syphercore.gameserver.model.actor.Creature;
import org.syphercore.gameserver.model.stats.IStatFunction;
import org.syphercore.gameserver.model.stats.Stat;

public class VampiricChanceFinalizer implements IStatFunction
{
	@Override
	public double calc(Creature creature, OptionalDouble base, Stat stat)
	{
		throwIfPresent(base);
		
		final double amount = creature.getStat().getValue(Stat.ABSORB_DAMAGE_PERCENT, 0) * 100;
		final double vampiricSum = creature.getStat().getVampiricSum();
		return amount > 0 ? Stat.defaultValue(creature, stat, Math.min(1, vampiricSum / amount / 100)) : 0;
	}
}
