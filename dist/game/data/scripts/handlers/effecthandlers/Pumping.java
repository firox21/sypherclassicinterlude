package handlers.effecthandlers;

import org.syphercore.gameserver.data.xml.FishingRodsData;
import org.syphercore.gameserver.enums.ShotType;
import org.syphercore.gameserver.model.StatSet;
import org.syphercore.gameserver.model.actor.Creature;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.effects.AbstractEffect;
import org.syphercore.gameserver.model.effects.EffectType;
import org.syphercore.gameserver.model.fishing.Fishing;
import org.syphercore.gameserver.model.fishing.FishingRod;
import org.syphercore.gameserver.model.item.Weapon;
import org.syphercore.gameserver.model.item.instance.Item;
import org.syphercore.gameserver.model.skill.Skill;
import org.syphercore.gameserver.network.SystemMessageId;
import org.syphercore.gameserver.network.serverpackets.ActionFailed;

/**
 * Pumping effect implementation.
 */
public class Pumping extends AbstractEffect
{
	private final double _power;
	
	public Pumping(StatSet params)
	{
		if (params.getString("power", null) == null)
		{
			throw new IllegalArgumentException(getClass().getSimpleName() + ": effect without power!");
		}
		_power = params.getDouble("power", 0);
	}
	
	@Override
	public boolean isInstant()
	{
		return true;
	}
	
	@Override
	public EffectType getEffectType()
	{
		return EffectType.FISHING;
	}
	
	@Override
	public void instant(Creature effector, Creature effected, Skill skill, Item item)
	{
		if (!effector.isPlayer())
		{
			return;
		}
		
		final Player player = effector.asPlayer();
		final Fishing fish = player.getFishCombat();
		if (fish == null)
		{
			// Pumping skill is available only while fishing
			player.sendPacket(SystemMessageId.YOU_MAY_ONLY_USE_THE_PUMPING_SKILL_WHILE_YOU_ARE_FISHING);
			player.sendPacket(ActionFailed.STATIC_PACKET);
			return;
		}
		final Weapon weaponItem = player.getActiveWeaponItem();
		final Item weaponInst = effector.getActiveWeaponInstance();
		if ((weaponInst == null) || (weaponItem == null))
		{
			return;
		}
		int ss = 1;
		int pen = 0;
		if (effector.isChargedShot(ShotType.FISH_SOULSHOTS))
		{
			ss = 2;
		}
		final FishingRod fishingRod = FishingRodsData.getInstance().getFishingRod(weaponItem.getId());
		final double gradeBonus = fishingRod.getFishingRodLevel() * 0.1; // TODO: Check this formula (is guessed)
		double fishingExpertise = player.getStat().getFishingExpertise();
		int dmg = (int) ((fishingRod.getFishingRodDamage() + fishingExpertise + _power) * gradeBonus * ss);
		// Penalty 5% less damage dealt
		if (player.getSkillLevel(1315) <= (skill.getLevel() - 2)) // 1315 - Fish Expertise
		{
			player.sendPacket(SystemMessageId.DUE_TO_YOUR_REELING_AND_OR_PUMPING_SKILL_BEING_THREE_OR_MORE_LEVELS_HIGHER_THAN_YOUR_FISHING_SKILL_A_5PERCEN_DAMAGE_PENALTY_WILL_BE_APPLIED);
			pen = (int) (dmg * 0.05);
			dmg -= pen;
		}
		if (ss > 1)
		{
			effector.unchargeShot(ShotType.FISH_SOULSHOTS);
		}
		
		fish.usePumping(dmg, pen);
	}
}
