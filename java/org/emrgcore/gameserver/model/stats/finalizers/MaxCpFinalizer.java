package org.emrgcore.gameserver.model.stats.finalizers;

import java.util.OptionalDouble;

import org.emrgcore.gameserver.model.actor.Creature;
import org.emrgcore.gameserver.model.actor.Player;
import org.emrgcore.gameserver.model.stats.BaseStat;
import org.emrgcore.gameserver.model.stats.IStatFunction;
import org.emrgcore.gameserver.model.stats.Stat;

public class MaxCpFinalizer implements IStatFunction
{
	@Override
	public double calc(Creature creature, OptionalDouble base, Stat stat)
	{
		throwIfPresent(base);
		
		double baseValue = creature.getTemplate().getBaseValue(stat, 0);
		final Player player = creature.asPlayer();
		if (player != null)
		{
			baseValue = player.getTemplate().getBaseCpMax(player.getLevel());
		}
		final double conBonus = creature.getCON() > 0 ? BaseStat.CON.calcBonus(creature) : 1;
		baseValue *= conBonus;
		return Stat.defaultValue(creature, stat, baseValue);
	}
}
