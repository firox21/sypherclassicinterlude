package org.syphercore.gameserver.model.stats.finalizers;

import java.util.OptionalDouble;

import org.syphercore.Config;
import org.syphercore.gameserver.model.actor.Creature;
import org.syphercore.gameserver.model.stats.BaseStat;
import org.syphercore.gameserver.model.stats.IStatFunction;
import org.syphercore.gameserver.model.stats.Stat;

public class PAttackSpeedFinalizer implements IStatFunction
{
	@Override
	public double calc(Creature creature, OptionalDouble base, Stat stat)
	{
		throwIfPresent(base);
		double baseValue = calcWeaponBaseValue(creature, stat);
		if (Config.CHAMPION_ENABLE && creature.isChampion())
		{
			baseValue *= Config.CHAMPION_SPD_ATK;
		}
		final double dexBonus = creature.getDEX() > 0 ? BaseStat.DEX.calcBonus(creature) : 1;
		double finalSpeed = defaultValue(creature, stat, baseValue) * dexBonus;
		return validateValue(creature, finalSpeed, 1, creature.isPlayable() ? Config.MAX_PATK_SPEED : Double.MAX_VALUE);
	}
	
	private double defaultValue(Creature creature, Stat stat, double baseValue)
	{
		final double mul = Math.max(creature.getStat().getMul(stat), 1);
		final double add = creature.getStat().getAdd(stat);
		return (baseValue * mul) + add + creature.getStat().getMoveTypeValue(stat, creature.getMoveType());
	}
}
