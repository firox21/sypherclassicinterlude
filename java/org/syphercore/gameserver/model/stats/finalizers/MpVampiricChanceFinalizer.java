package org.syphercore.gameserver.model.stats.finalizers;

import java.util.OptionalDouble;

import org.syphercore.gameserver.model.actor.Creature;
import org.syphercore.gameserver.model.stats.IStatFunction;
import org.syphercore.gameserver.model.stats.Stat;

public class MpVampiricChanceFinalizer implements IStatFunction
{
	@Override
	public double calc(Creature creature, OptionalDouble base, Stat stat)
	{
		throwIfPresent(base);
		
		final double amount = creature.getStat().getValue(Stat.ABSORB_MANA_DAMAGE_PERCENT, 0) * 100;
		final double mpVampiricSum = creature.getStat().getMpVampiricSum();
		return amount > 0 ? Stat.defaultValue(creature, stat, Math.min(1, mpVampiricSum / amount / 100)) : 0;
	}
}
