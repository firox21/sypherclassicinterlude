package handlers.itemhandlers;

import java.util.List;

import org.syphercore.gameserver.enums.ItemSkillType;
import org.syphercore.gameserver.enums.ShotType;
import org.syphercore.gameserver.handler.IItemHandler;
import org.syphercore.gameserver.model.WorldObject;
import org.syphercore.gameserver.model.actor.Playable;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.holders.ItemSkillHolder;
import org.syphercore.gameserver.model.item.Weapon;
import org.syphercore.gameserver.model.item.instance.Item;
import org.syphercore.gameserver.model.item.type.ActionType;
import org.syphercore.gameserver.model.item.type.WeaponType;
import org.syphercore.gameserver.network.SystemMessageId;
import org.syphercore.gameserver.network.serverpackets.MagicSkillUse;
import org.syphercore.gameserver.util.Broadcast;

public class FishShots implements IItemHandler
{
	@Override
	public boolean useItem(Playable playable, Item item, boolean forceUse)
	{
		if (!playable.isPlayer())
		{
			playable.sendPacket(SystemMessageId.YOUR_PET_CANNOT_CARRY_THIS_ITEM);
			return false;
		}
		
		final Player player = playable.asPlayer();
		final Item weaponInst = player.getActiveWeaponInstance();
		final Weapon weaponItem = player.getActiveWeaponItem();
		if ((weaponInst == null) || (weaponItem.getItemType() != WeaponType.FISHINGROD))
		{
			return false;
		}
		
		if (player.isChargedShot(ShotType.FISH_SOULSHOTS))
		{
			return false;
		}
		
		final long count = item.getCount();
		final boolean gradeCheck = item.isEtcItem() && (item.getEtcItem().getDefaultAction() == ActionType.FISHINGSHOT) && (weaponInst.getTemplate().getCrystalTypePlus() == item.getTemplate().getCrystalTypePlus());
		if (!gradeCheck)
		{
			player.sendPacket(SystemMessageId.THAT_IS_THE_WRONG_GRADE_OF_SOULSHOT_FOR_THAT_FISHING_POLE);
			return false;
		}
		
		if (count < 1)
		{
			return false;
		}
		
		player.chargeShot(ShotType.FISH_SOULSHOTS);
		player.destroyItemWithoutTrace("Consume", item.getObjectId(), 1, null, false);
		final WorldObject oldTarget = player.getTarget();
		player.setTarget(player);
		
		final List<ItemSkillHolder> skills = item.getTemplate().getSkills(ItemSkillType.NORMAL);
		if (skills == null)
		{
			LOGGER.warning(getClass().getSimpleName() + ": is missing skills!");
			return false;
		}
		
		skills.forEach(holder -> Broadcast.toSelfAndKnownPlayersInRadius(player, new MagicSkillUse(player, player, holder.getSkillId(), holder.getSkillLevel(), 0, 0), 600));
		player.setTarget(oldTarget);
		return true;
	}
}
