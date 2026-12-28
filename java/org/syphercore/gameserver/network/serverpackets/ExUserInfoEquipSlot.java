package org.syphercore.gameserver.network.serverpackets;

import org.syphercore.commons.network.WritableBuffer;
import org.syphercore.gameserver.enums.InventorySlot;
import org.syphercore.gameserver.model.VariationInstance;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.item.instance.Item;
import org.syphercore.gameserver.model.itemcontainer.PlayerInventory;
import org.syphercore.gameserver.network.GameClient;
import org.syphercore.gameserver.network.ServerPackets;

public class ExUserInfoEquipSlot extends AbstractMaskPacket<InventorySlot> {
	private final Player _player;
	private final byte[] _masks = {
		(byte) 0x00, (byte) 0x00, (byte) 0x00, (byte) 0x00, (byte) 0x00
	};

	public ExUserInfoEquipSlot(final Player player) {
		this(player, true);
	}

	public ExUserInfoEquipSlot(final Player player, final boolean addAll) {
		_player = player;
		if (addAll)
			addComponentType(InventorySlot.values());
	}

	protected @Override final byte[] getMasks() {
		return _masks;
	}

	public @Override void writeImpl(final GameClient client, final WritableBuffer buffer) {
		ServerPackets.EX_USER_INFO_EQUIP_SLOT.writeId(this, buffer);
		buffer.writeInt(_player.getObjectId());
		buffer.writeShort(InventorySlot.values().length);
		buffer.writeBytes(_masks);
		final PlayerInventory inventory = _player.getInventory();
		final Item costumeItem = inventory.getPaperdollItem(InventorySlot.BROOCH.getSlot());
		for (final InventorySlot slot : InventorySlot.values()) {
			if (!containsMask(slot))
				continue;
			final VariationInstance augment = inventory.getPaperdollAugmentation(slot.getSlot());
			buffer.writeShort(22); // 10 + 4 * 3
			buffer.writeInt(inventory.getPaperdollObjectId(slot.getSlot()));
			buffer.writeInt(inventory.getPaperdollItemId(slot.getSlot()));
			buffer.writeInt(augment != null ? augment.getOption1Id() : 0x00);
			buffer.writeInt(augment != null ? augment.getOption2Id() : 0x00);
			final boolean hasCostume = slot == InventorySlot.CHEST && costumeItem != null;
			buffer.writeInt(!_player.isPreviewItem() && hasCostume ? costumeItem.getId() : inventory.getPaperdollItemVisualId(slot.getSlot()));
		}
	}
}