package org.syphercore.gameserver.model.stats.finalizers;

import java.util.OptionalDouble;

import org.syphercore.Config;
import org.syphercore.gameserver.data.xml.EnchantItemHPBonusData;
import org.syphercore.gameserver.model.actor.Creature;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.actor.instance.Pet;
import org.syphercore.gameserver.model.item.ItemTemplate;
import org.syphercore.gameserver.model.item.instance.Item;
import org.syphercore.gameserver.model.itemcontainer.Inventory;
import org.syphercore.gameserver.model.stats.BaseStat;
import org.syphercore.gameserver.model.stats.IStatFunction;
import org.syphercore.gameserver.model.stats.Stat;

public class MaxHpFinalizer implements IStatFunction
{
	@Override
	public double calc(Creature creature, OptionalDouble base, Stat stat)
	{
		throwIfPresent(base);
		
		double baseValue = creature.getTemplate().getBaseValue(stat, 0);
		if (creature.isPet())
		{
			final Pet pet = creature.asPet();
			baseValue = pet.getPetLevelData().getPetMaxHP();
		}
		else if (creature.isPlayer())
		{
			final Player player = creature.asPlayer();
			if (player != null)
			{
				baseValue = player.getTemplate().getBaseHpMax(player.getLevel());
			}
		}
		
		final double conBonus = creature.getCON() > 0 ? BaseStat.CON.calcBonus(creature) : 1;
		baseValue *= conBonus;
		
		return defaultValue(creature, stat, baseValue);
	}
	
	private static double defaultValue(Creature creature, Stat stat, double baseValue)
	{
		double mul = creature.getStat().getMul(stat);
		double add = creature.getStat().getAdd(stat);
		
		double maxHp = (mul * baseValue) + add + creature.getStat().getMoveTypeValue(stat, creature.getMoveType());
		final boolean isPlayer = creature.isPlayer();
		
		final Inventory inv = creature.getInventory();
		if (inv == null)
		{
			if (isPlayer)
			{
				if (creature.asPlayer().isCursedWeaponEquipped())
				{
					return Double.MAX_VALUE;
				}
				
				mul = creature.getStat().getMul(Stat.HP_LIMIT);
				add = creature.getStat().getAdd(Stat.HP_LIMIT);
				return Math.min(maxHp, (Config.MAX_HP * mul) + add);
			}
			return maxHp;
		}
		
		boolean shouldLiftLimit = false;
		
		// Add maxHP bonus from items
		for (Item item : inv.getPaperdollItems())
		{
			maxHp += item.getTemplate().getStats(stat, 0);
			
			// Apply enchanted item bonus HP
			if (item.isArmor() && item.isEnchanted())
			{
				final int bodyPart = item.getTemplate().getBodyPart();
				if ((bodyPart != ItemTemplate.SLOT_NECK) && (bodyPart != ItemTemplate.SLOT_LR_EAR) && (bodyPart != ItemTemplate.SLOT_LR_FINGER))
				{
					maxHp += EnchantItemHPBonusData.getInstance().getHPBonus(item);
				}
			}
			
			if (item.isWeapon() && item.getWeaponItem().isDragonWeapon())
			{
				shouldLiftLimit = true;
			}
		}
		
		final double hpLimit;
		if (isPlayer && !shouldLiftLimit && !creature.asPlayer().isCursedWeaponEquipped())
		{
			mul = creature.getStat().getMul(Stat.HP_LIMIT);
			add = creature.getStat().getAdd(Stat.HP_LIMIT);
			hpLimit = (Config.MAX_HP * mul) + add;
		}
		else
		{
			hpLimit = Double.MAX_VALUE;
		}
		
		return Math.min(maxHp, hpLimit);
	}
}
