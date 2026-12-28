package org.syphercore.gameserver.model.stats.finalizers;

import java.util.OptionalDouble;

import org.syphercore.gameserver.model.actor.Creature;
import org.syphercore.gameserver.model.stats.IStatFunction;
import org.syphercore.gameserver.model.stats.Stat;

public class PAccuracyFinalizer implements IStatFunction
{
	@Override
	public double calc(Creature creature, OptionalDouble base, Stat stat)
	{
		throwIfPresent(base);
		
		double baseValue = calcWeaponPlusBaseValue(creature, stat);
		
		// [Square(DEX)] * 5 + level + weapon hitbonus;
		final int level = creature.getLevel();
		baseValue += (Math.sqrt(creature.getDEX()) * 6) + level;
		if (level > 69)
		{
			baseValue += level - 69;
		}
		if (level > 77)
		{
			baseValue += level - 76;
		}
		
		// if (creature.isPlayer())
		// {
		// Enchanted gloves bonus
		// baseValue += calcEnchantBodyPart(creature, ItemTemplate.SLOT_GLOVES);
		// }
		
		return Stat.defaultValue(creature, stat, baseValue);
	}
	
	/*
	 * @Override public double calcEnchantBodyPartBonus(int enchantLevel, boolean isBlessed) { if (isBlessed) { return (0.3 * Math.max(enchantLevel - 3, 0)) + (0.3 * Math.max(enchantLevel - 6, 0)); } return (0.2 * Math.max(enchantLevel - 3, 0)) + (0.2 * Math.max(enchantLevel - 6, 0)); }
	 */
}
