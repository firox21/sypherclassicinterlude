package org.syphercore.gameserver.network.clientpackets;

import java.util.Arrays;
import java.util.function.Predicate;

import org.syphercore.gameserver.taskmanagers.AttackStanceTaskManager;
import org.syphercore.Config;
import org.syphercore.gameserver.data.xml.VariationData;
import org.syphercore.gameserver.enums.ItemLocation;
import org.syphercore.gameserver.model.VariationInstance;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.actor.request.EnchantItemAttributeRequest;
import org.syphercore.gameserver.model.actor.request.EnchantItemRequest;
import org.syphercore.gameserver.model.item.Armor;
import org.syphercore.gameserver.model.item.Weapon;
import org.syphercore.gameserver.model.item.instance.Item;
import org.syphercore.gameserver.model.options.Variation;
import org.syphercore.gameserver.model.options.VariationFee;
import org.syphercore.gameserver.model.skill.AbnormalType;
import org.syphercore.gameserver.network.SystemMessageId;
import org.syphercore.gameserver.network.serverpackets.ExVariationCancelResult;
import org.syphercore.gameserver.network.serverpackets.ExVariationResult;
import org.syphercore.gameserver.network.serverpackets.InventoryUpdate;
import org.syphercore.gameserver.util.Util;

public abstract class AbstractRefinePacket extends ClientPacket {
	public static final boolean isValid(final Player player, final Item item, final Item mineralItem, final Item feeItem, final VariationFee fee) {
		if ((fee == null) || !isValid(player, item, mineralItem) || (feeItem.getOwnerId() != player.getObjectId()) || (feeItem.getItemLocation() != ItemLocation.INVENTORY))
			return false;
		if (fee.getItemId() != feeItem.getId())
			return false;
		if (fee.getItemCount() > feeItem.getCount())
			return false;
		return true;
	}

	public static final boolean isValid(final Player player, final Item item, final Item mineralItem) {
		return isValidToAugmentAgain(player, item) && mineralItem.getOwnerId() == player.getObjectId() && mineralItem.getItemLocation() == ItemLocation.INVENTORY;
	}

	public static final boolean isValid(final Player player, final Item item) {
		return !item.isAugmented() && isValidToAugmentAgain(player, item);
	}

	/** Like {@link #isValid(Player, Item)}, but an augmented item passes too: the Augment window removes the old augmentation itself. */
	public static final boolean isValidToAugmentAgain(final Player player, final Item item) {
		if (!isValid(player) || (item.getOwnerId() != player.getObjectId()) || item.isHeroItem())
			return false;
		if (item.isShadowItem() || item.isCommonItem() || item.isEtcItem() || item.isTimeLimitedItem())
			return false;
		if (item.isPvp() && !Config.ALT_ALLOW_AUGMENT_PVP_ITEMS)
			return false;
		switch (item.getItemLocation()) {
			case INVENTORY, PAPERDOLL -> {
				break;
			}
			default -> {
				return false;
			}
		}
		if (!(item.getTemplate() instanceof Weapon) && !(item.getTemplate() instanceof Armor))
			return false;
		if (Arrays.binarySearch(Config.AUGMENTATION_BLACKLIST, item.getId()) >= 0)
			return false;
		return true;
	}

	public static final boolean isValid(final Player player) {
		if (AttackStanceTaskManager.getInstance().hasAttackStanceTask(player) || (player.getPvpFlag() != 0)) {
			player.sendMessage("You cannot augment items while in combat or flagged.");
			return false;
		}
		if (player.isInStoreMode()) {
			player.sendPacket(SystemMessageId.YOU_CANNOT_AUGMENT_ITEMS_WHILE_A_PRIVATE_STORE_OR_PRIVATE_WORKSHOP_IS_IN_OPERATION);
			return false;
		}
		if (player.getActiveTradeList() != null) {
			player.sendPacket(SystemMessageId.YOU_CANNOT_AUGMENT_ITEMS_WHILE_ENGAGED_IN_TRADE_ACTIVITIES);
			return false;
		}
		if (player.isDead()) {
			player.sendPacket(SystemMessageId.YOU_CANNOT_AUGMENT_ITEMS_WHILE_DEAD);
			return false;
		}
		if (player.hasBlockActions() && player.hasAbnormalType(AbnormalType.PARALYZE)) {
			player.sendPacket(SystemMessageId.YOU_CANNOT_AUGMENT_ITEMS_WHILE_PARALYZED);
			return false;
		}
		if (player.isFishing()) {
			player.sendPacket(SystemMessageId.YOU_CANNOT_AUGMENT_ITEMS_WHILE_FISHING);
			return false;
		}
		if (player.isSitting()) {
			player.sendPacket(SystemMessageId.YOU_CANNOT_AUGMENT_ITEMS_WHILE_SITTING_DOWN);
			return false;
		}
		if (player.isCursedWeaponEquipped() || player.hasRequest(EnchantItemRequest.class, EnchantItemAttributeRequest.class) || player.isProcessingTransaction())
			return false;
		return true;
	}

	/** Added to the first option id of the result when the server augments again right after: the window then plays the next animation. */
	public static final int MORE_TO_COME = 1000000;

	public static final boolean doAugment(final Player player, final int targetItemObjId, final int mineralItemObjId, final int feeItemObjId, final long feeCount, final boolean unequip) {
		return doAugment(player, targetItemObjId, mineralItemObjId, feeItemObjId, feeCount, unequip, augment -> false);
	}

	public static final boolean doAugment(final Player player, final int targetItemObjId, final int mineralItemObjId, final int feeItemObjId, final long feeCount, final boolean unequip, final Predicate<VariationInstance> moreToCome) {
		final Item targetItem = player.getInventory().getItemByObjectId(targetItemObjId);
		if (targetItem == null)
			return false;
		final Item mineralItem = player.getInventory().getItemByObjectId(mineralItemObjId);
		if (mineralItem == null)
			return false;
		final Item feeItem = player.getInventory().getItemByObjectId(feeItemObjId);
		if (feeItem == null)
			return false;
		final VariationFee fee = VariationData.getInstance().getFee(targetItem.getId(), mineralItem.getId());
		if (targetItem.isAugmented() || !isValid(player, targetItem, mineralItem, feeItem, fee) || (feeCount != fee.getItemCount())) {
			player.sendPacket(new ExVariationResult(0, 0, false));
			player.sendPacket(SystemMessageId.AUGMENTATION_FAILED_DUE_TO_INAPPROPRIATE_CONDITIONS);
			return false;
		}
		final Variation variation = VariationData.getInstance().getVariation(mineralItem.getId());
		if (variation == null) {
			player.sendPacket(new ExVariationResult(0, 0, false));
			return false;
		}
		final VariationInstance augment = VariationData.getInstance().generateRandomVariation(variation, targetItem);
		if (augment == null) {
			player.sendPacket(new ExVariationResult(0, 0, false));
			return false;
		}
		// unequip item
		final InventoryUpdate iu = new InventoryUpdate();
		if (targetItem.isEquipped()) {
			if (unequip) {
				for (final Item itm : player.getInventory().unEquipItemInSlotAndRecord(targetItem.getLocationSlot())) {
					iu.addModifiedItem(itm);
				}
			}
			player.broadcastUserInfo();
		}
		// consume the life stone
		if (!player.destroyItem("RequestRefine", mineralItem, 1, null, false))
			return false;
		// consume the gemstones
		if (!player.destroyItem("RequestRefine", feeItem, feeCount, null, false))
			return false;
		targetItem.setAugmentation(augment, true);
		player.sendPacket(new ExVariationResult(augment.getOption1Id() + (moreToCome.test(augment) ? MORE_TO_COME : 0), augment.getOption2Id(), true));
		iu.addModifiedItem(targetItem);
		player.sendInventoryUpdate(iu);
		return true;
	}

	public static final boolean removeAugment(final Player player, final int targetItemObjId, final boolean unequip) {
		final Item targetItem = player.getInventory().getItemByObjectId(targetItemObjId);
		if (targetItem == null) {
			player.sendPacket(ExVariationCancelResult.STATIC_PACKET_FAILURE);
			return false;
		}
		if (targetItem.getOwnerId() != player.getObjectId()) {
			Util.handleIllegalPlayerAction(player, "Warning!! Character " + player.getName() + " of account " + player.getAccountName() + " tryied to augment item that doesn't own.", Config.DEFAULT_PUNISH);
			return false;
		}
		// cannot remove augmentation from a not augmented item
		if (!targetItem.isAugmented()) {
			player.sendPacket(SystemMessageId.AUGMENTATION_REMOVAL_CAN_ONLY_BE_DONE_ON_AN_AUGMENTED_ITEM);
			player.sendPacket(ExVariationCancelResult.STATIC_PACKET_FAILURE);
			return false;
		}
		// get the price
		final long price = VariationData.getInstance().getCancelFee(targetItem.getId(), targetItem.getAugmentation().getMineralId());
		if (price < 0) {
			player.sendPacket(ExVariationCancelResult.STATIC_PACKET_FAILURE);
			return false;
		}
		// try to reduce the players adena
		if (!player.reduceAdena("RequestRefineCancel", price, targetItem, true)) {
			player.sendPacket(ExVariationCancelResult.STATIC_PACKET_FAILURE);
			player.sendPacket(SystemMessageId.YOU_DO_NOT_HAVE_ENOUGH_ADENA);
			return false;
		}
		// unequip item
		final InventoryUpdate iu = new InventoryUpdate();
		if (targetItem.isEquipped()) {
			if (unequip) {
				for (final Item itm : player.getInventory().unEquipItemInSlotAndRecord(targetItem.getLocationSlot())) {
					iu.addModifiedItem(itm);
				}
			}
		}
		// remove the augmentation
		targetItem.removeAugmentation();
		// send ExVariationCancelResult
		player.sendPacket(ExVariationCancelResult.STATIC_PACKET_SUCCESS);
		// send inventory update
		iu.addModifiedItem(targetItem);
		player.sendInventoryUpdate(iu);
		return true;
	}
}