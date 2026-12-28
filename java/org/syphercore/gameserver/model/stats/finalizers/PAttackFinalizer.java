package org.syphercore.gameserver.model.stats.finalizers;

import java.util.OptionalDouble;

import org.syphercore.Config;
import org.syphercore.gameserver.model.actor.Creature;
import org.syphercore.gameserver.model.stats.BaseStat;
import org.syphercore.gameserver.model.stats.IStatFunction;
import org.syphercore.gameserver.model.stats.Stat;

public class PAttackFinalizer implements IStatFunction
{
	@Override
	public double calc(Creature creature, OptionalDouble base, Stat stat)
	{
		throwIfPresent(base);
		
		double baseValue = calcWeaponBaseValue(creature, stat);
		baseValue += calcEnchantedItemBonus(creature, stat);
		
		if (Config.CHAMPION_ENABLE && creature.isChampion())
		{
			baseValue *= Config.CHAMPION_ATK;
		}
		if (creature.isRaid())
		{
			baseValue *= Config.RAID_PATTACK_MULTIPLIER;
		}
		double baseStr = BaseStat.STR.calcBonus(creature);
		double finalValue = defaultValue(creature, stat, baseValue) * baseStr * creature.getLevelMod();
		return validateValue(creature, finalValue, 0, creature.isPlayable() ? Config.MAX_PATK : Double.MAX_VALUE);
	}
	
	private double defaultValue(Creature creature, Stat stat, double baseValue)
	{
		final double mul = Math.max(creature.getStat().getMul(stat), 1);
		final double add = creature.getStat().getAdd(stat);
		if (creature.getId() == 25299)
		{
			System.out.println("Mul is " + mul + " add is " + add + " and stat is " + stat);
			System.out.println("return formula is " + (baseValue * mul) + add + creature.getStat().getMoveTypeValue(stat, creature.getMoveType()));
		}
		return (baseValue * mul) + add + creature.getStat().getMoveTypeValue(stat, creature.getMoveType());
	}
}
