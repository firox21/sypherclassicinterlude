package org.syphercore.gameserver.model.stats.finalizers;

import java.util.OptionalDouble;

import org.syphercore.Config;
import org.syphercore.gameserver.model.actor.Creature;
import org.syphercore.gameserver.model.item.ItemTemplate;
import org.syphercore.gameserver.model.item.instance.Item;
import org.syphercore.gameserver.model.stats.BaseStat;
import org.syphercore.gameserver.model.stats.IStatFunction;
import org.syphercore.gameserver.model.stats.Stat;

public class MCritRateFinalizer implements IStatFunction
{
	private static final int FIRST_MASTERWORK_ITEM_ID = 10870;
	private static final int LAST_MASTERWORK_ITEM_ID = 11604;
	private static final double MASTERWORK_BONUS = 1.25;
	
	@Override
	public double calc(Creature creature, OptionalDouble base, Stat stat)
	{
		throwIfPresent(base);
		
		double baseValue = calcWeaponPlusBaseValue(creature, stat);
		if (creature.isPlayer())
		{
			// Enchanted legs bonus
			baseValue += calcEnchantBodyPart(creature, ItemTemplate.SLOT_LEGS);
		}
		
		final double witBonus = creature.getWIT() > 0 ? BaseStat.WIT.calcBonus(creature) : 1;
		
		// Wearing masterwork gear raises the rate once, however many pieces are worn.
		if (creature.isPlayer() && hasMasterworkItem(creature))
		{
			baseValue *= MASTERWORK_BONUS;
		}
		
		final double maxMagicalCritRate;
		if (creature.isPlayable())
		{
			maxMagicalCritRate = Config.MAX_MCRIT_RATE + creature.getStat().getValue(Stat.ADD_MAX_MAGIC_CRITICAL_RATE, 0);
		}
		else
		{
			maxMagicalCritRate = Double.MAX_VALUE;
		}
		
		return validateValue(creature, Stat.defaultValue(creature, stat, baseValue * witBonus * 10), 0, maxMagicalCritRate);
	}
	
	private boolean hasMasterworkItem(Creature creature)
	{
		for (Item item : creature.getInventory().getPaperdollItems())
		{
			if ((item.getId() >= FIRST_MASTERWORK_ITEM_ID) && (item.getId() <= LAST_MASTERWORK_ITEM_ID))
			{
				return true;
			}
		}
		return false;
	}
	
	@Override
	public double calcEnchantBodyPartBonus(int enchantLevel, boolean isBlessed)
	{
		if (isBlessed)
		{
			return (0.5 * Math.max(enchantLevel - 3, 0)) + (0.5 * Math.max(enchantLevel - 6, 0));
		}
		return (0.34 * Math.max(enchantLevel - 3, 0)) + (0.34 * Math.max(enchantLevel - 6, 0));
	}
}
