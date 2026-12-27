package org.emrgcore.gameserver.model.stats.finalizers;

import java.util.OptionalDouble;

import org.emrgcore.gameserver.model.actor.Creature;
import org.emrgcore.gameserver.model.actor.Player;
import org.emrgcore.gameserver.model.stats.BaseStat;
import org.emrgcore.gameserver.model.stats.IStatFunction;
import org.emrgcore.gameserver.model.stats.Stat;

public class BaseStatFinalizer implements IStatFunction
{
	@Override
	public double calc(Creature creature, OptionalDouble base, Stat stat)
	{
		throwIfPresent(base);
		
		// Apply template value
		double baseValue = creature.getTemplate().getBaseValue(stat, 0);
		
		// Should not apply armor set and henna bonus to summons.
		if (creature.isPlayer())
		{
			final Player player = creature.asPlayer();
			
			// Armor sets calculation
			baseValue += player.getInventory().getPaperdollCache().getBaseStatValue(player, BaseStat.valueOf(stat));
			
			// Henna calculation
			baseValue += player.getHennaValue(BaseStat.valueOf(stat));
		}
		return validateValue(creature, Stat.defaultValue(creature, stat, baseValue), 1, BaseStat.MAX_STAT_VALUE - 1);
	}
}
