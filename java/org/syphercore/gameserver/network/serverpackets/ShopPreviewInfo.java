package org.syphercore.gameserver.network.serverpackets;

import java.util.Map;

import org.syphercore.commons.network.WritableBuffer;
import org.syphercore.gameserver.model.itemcontainer.Inventory;
import org.syphercore.gameserver.network.GameClient;
import org.syphercore.gameserver.network.ServerPackets;

/**
 */
public class ShopPreviewInfo extends ServerPacket {
	private final Map<Integer, Integer> _itemlist;

	public ShopPreviewInfo(final Map<Integer, Integer> itemlist) {
		_itemlist = itemlist;
	}

	public @Override void writeImpl(final GameClient client, final WritableBuffer buffer) {
		ServerPackets.SHOP_PREVIEW_INFO.writeId(this, buffer);
		buffer.writeInt(Inventory.PAPERDOLL_TOTALSLOTS);
		// Slots
		buffer.writeInt(getFromList(Inventory.PAPERDOLL_UNDER));
		buffer.writeInt(getFromList(Inventory.PAPERDOLL_REAR));
		buffer.writeInt(getFromList(Inventory.PAPERDOLL_LEAR));
		buffer.writeInt(getFromList(Inventory.PAPERDOLL_NECK));
		buffer.writeInt(getFromList(Inventory.PAPERDOLL_RFINGER));
		buffer.writeInt(getFromList(Inventory.PAPERDOLL_LFINGER));
		buffer.writeInt(getFromList(Inventory.PAPERDOLL_HEAD));
		buffer.writeInt(getFromList(Inventory.PAPERDOLL_RHAND));
		buffer.writeInt(getFromList(Inventory.PAPERDOLL_LHAND));
		buffer.writeInt(getFromList(Inventory.PAPERDOLL_GLOVES));
		buffer.writeInt(getFromList(Inventory.PAPERDOLL_CHEST));
		buffer.writeInt(getFromList(Inventory.PAPERDOLL_LEGS));
		buffer.writeInt(getFromList(Inventory.PAPERDOLL_FEET));
		buffer.writeInt(getFromList(Inventory.PAPERDOLL_CLOAK));
		buffer.writeInt(getFromList(Inventory.PAPERDOLL_RHAND));
		buffer.writeInt(getFromList(Inventory.PAPERDOLL_HAIR));
		buffer.writeInt(getFromList(Inventory.PAPERDOLL_HAIR2));
		buffer.writeInt(getFromList(Inventory.PAPERDOLL_RBRACELET));
		buffer.writeInt(getFromList(Inventory.PAPERDOLL_LBRACELET));
	}

	private final int getFromList(final int key) {
		return (_itemlist.containsKey(key) ? _itemlist.get(key) : 0);
	}
}
