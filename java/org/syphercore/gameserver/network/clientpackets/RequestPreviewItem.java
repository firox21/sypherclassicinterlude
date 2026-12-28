package org.syphercore.gameserver.network.clientpackets;

import java.util.HashMap;
import java.util.Map;

import org.syphercore.Config;
import org.syphercore.commons.threads.ThreadPool;
import org.syphercore.gameserver.data.xml.BuyListData;
import org.syphercore.gameserver.enums.Race;
import org.syphercore.gameserver.model.WorldObject;
import org.syphercore.gameserver.model.actor.Npc;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.actor.instance.Merchant;
import org.syphercore.gameserver.model.buylist.Product;
import org.syphercore.gameserver.model.buylist.ProductList;
import org.syphercore.gameserver.model.item.Armor;
import org.syphercore.gameserver.model.item.ItemTemplate;
import org.syphercore.gameserver.model.item.Weapon;
import org.syphercore.gameserver.model.item.type.ArmorType;
import org.syphercore.gameserver.model.item.type.WeaponType;
import org.syphercore.gameserver.model.itemcontainer.Inventory;
import org.syphercore.gameserver.network.PacketLogger;
import org.syphercore.gameserver.network.SystemMessageId;
import org.syphercore.gameserver.network.serverpackets.ActionFailed;
import org.syphercore.gameserver.network.serverpackets.ExUserInfoEquipSlot;
import org.syphercore.gameserver.network.serverpackets.ShopPreviewInfo;
import org.syphercore.gameserver.util.Util;

/**
 */
public class RequestPreviewItem extends ClientPacket {
	@SuppressWarnings("unused")
	private int _unk;
	private int _listId;
	private int _count;
	private int[] _items;

	private class RemoveWearItemsTask implements Runnable {
		private final Player _player;

		protected RemoveWearItemsTask(final Player player) {
			_player = player;
		}

		 public @Override void run() {
			try {
				_player.setPreviewItem(false);
				_player.sendPacket(SystemMessageId.YOU_ARE_NO_LONGER_TRYING_ON_EQUIPMENT_2);
				_player.sendPacket(new ExUserInfoEquipSlot(_player));
			} catch (Exception e) {
				PacketLogger.warning(getClass().getSimpleName() + ": " + e.getMessage());
			}
		}
	}

	protected @Override void readImpl() {
		_unk = readInt();
		_listId = readInt();
		_count = Math.max(readInt(), 0);
		if (_count > 100)
			return; // prevent too long lists
		// Create _items table that will contain all ItemID to Wear
		_items = new int[_count];
		// Fill _items table with all ItemID to Wear
		for (int i = 0; i < _count; i++) {
			_items[i] = readInt();
		}
	}

	 protected @Override void runImpl() {
		if (_items == null) 
			return;
		final Player player = getPlayer();
		if (player == null) 
			return;
		if (!getClient().getFloodProtectors().canPerformTransaction()) {
			player.sendMessage("You are buying too fast.");
			return;
		}
		// If Alternate rule Karma punishment is set to true, forbid Wear to player with Karma
		if (!Config.ALT_GAME_KARMA_PLAYER_CAN_SHOP && (player.getReputation() < 0)) 
			return;
		// Check current target of the player and the INTERACTION_DISTANCE
		final WorldObject target = player.getTarget();
		if (!player.isGM() && ((target == null) // No target (i.e. GM Shop)
			|| !(target instanceof Merchant) // Target not a merchant
			|| !player.isInsideRadius2D(target, Npc.INTERACTION_DISTANCE) // Distance is too far
		)) {
			return;
		}
		if (_count < 1 || _listId >= 4000000) {
			player.sendPacket(ActionFailed.STATIC_PACKET);
			return;
		}
		// Get the current merchant targeted by the player
		final Merchant merchant = (target instanceof Merchant) ? (Merchant) target : null;
		if (merchant == null) {
			PacketLogger.warning(getClass().getSimpleName() + ": Null merchant!");
			return;
		}
		final ProductList buyList = BuyListData.getInstance().getBuyList(_listId);
		if (buyList == null) {
			Util.handleIllegalPlayerAction(player, "Warning!! Character " + player.getName() + " of account " + player.getAccountName() + " sent a false BuyList list_id " + _listId, Config.DEFAULT_PUNISH);
			return;
		}
		long totalPrice = 0;
		final Map<Integer, Integer> itemList = new HashMap<>();
		for (int i = 0; i < _count; i++) {
			final int itemId = _items[i];
			final Product product = buyList.getProductByItemId(itemId);
			if (product == null) {
				Util.handleIllegalPlayerAction(player, "Warning!! Character " + player.getName() + " of account " + player.getAccountName() + " sent a false BuyList list_id " + _listId + " and item_id "
					+ itemId, Config.DEFAULT_PUNISH);
				return;
			}
			final ItemTemplate template = product.getItem();
			if (template == null)
				continue;
			final int slot = Inventory.getPaperdollIndex(template.getBodyPart());
			if (slot < 0)
				continue;
			if (template instanceof Weapon) {
				if (player.getRace() == Race.KAMAEL) {
					if (template.getItemType() == WeaponType.NONE)
						continue;
					else if ((template.getItemType() == WeaponType.RAPIER) || (template.getItemType() == WeaponType.CROSSBOW) || (template.getItemType() == WeaponType.ANCIENTSWORD))
						continue;
				}
			}
			else if (template instanceof Armor) {
				if ((player.getRace() == Race.KAMAEL) && ((template.getItemType() == ArmorType.HEAVY) || (template.getItemType() == ArmorType.MAGIC))) 
					continue;
			}
			if (itemList.containsKey(slot)) {
				player.sendPacket(SystemMessageId.YOU_CAN_NOT_TRY_THOSE_ITEMS_ON_AT_THE_SAME_TIME);
				return;
			}
			itemList.put(slot, itemId);
			totalPrice += Config.WEAR_PRICE;
			if (totalPrice > Inventory.MAX_ADENA) {
				Util.handleIllegalPlayerAction(player, "Warning!! Character " + player.getName() + " of account " + player.getAccountName() + " tried to purchase over " + Inventory.MAX_ADENA
					+ " adena worth of goods.", Config.DEFAULT_PUNISH);
				return;
			}
		}
		// Charge buyer and add tax to castle treasury if not owned by npc clan because a Try On is not Free
		if ((totalPrice < 0) || !player.reduceAdena("Wear", totalPrice, player.getLastFolkNPC(), true)) {
			player.sendPacket(SystemMessageId.YOU_DO_NOT_HAVE_ENOUGH_ADENA);
			return;
		}
		if (!itemList.isEmpty()) {
			player.setPreviewItem(true);
			player.sendPacket(new ShopPreviewInfo(itemList));
			ThreadPool.schedule(new RemoveWearItemsTask(player), Config.WEAR_DELAY * 1000);
		}
	}
}