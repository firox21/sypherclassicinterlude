package org.syphercore.gameserver.model.stats.finalizers;

import java.util.OptionalDouble;

import org.syphercore.gameserver.enums.Race;
import org.syphercore.gameserver.model.actor.Creature;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.item.instance.Item;
import org.syphercore.gameserver.model.stats.IStatFunction;
import org.syphercore.gameserver.model.stats.Stat;

public class ShotsBonusFinalizer implements IStatFunction
{
	@Override
	public double calc(Creature creature, OptionalDouble base, Stat stat)
	{
		throwIfPresent(base);
		
		double baseValue = 1;
		final Player player = creature.asPlayer();
		if (player != null)
		{
			final Item weapon = player.getActiveWeaponInstance();
			if ((weapon != null) && weapon.isEnchanted())
			{
				baseValue += (weapon.getEnchantLevel() * 0.3) / 100;
			}
			
			if (isMageCaster(player))
			{
				if ((player.getActiveShappireJewel() != null))
				{
					baseValue += player.getActiveShappireJewel().getBonus();
				}
			}
			else if (player.getActiveRubyJewel() != null)
			{
				baseValue += player.getActiveRubyJewel().getBonus();
			}
		}
		return Stat.defaultValue(creature, stat, baseValue);
	}
	
	private boolean isMageCaster(Player player)
	{
		return player.isMageClass() && (player.getRace() != Race.ORC);
	}
}
