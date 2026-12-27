package org.emrgcore.gameserver.network.serverpackets;

import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;

import org.emrgcore.commons.network.WritableBuffer;
import org.emrgcore.gameserver.instancemanager.CastleManorManager;
import org.emrgcore.gameserver.model.CropProcure;
import org.emrgcore.gameserver.model.actor.Player;
import org.emrgcore.gameserver.model.item.instance.Item;
import org.emrgcore.gameserver.network.GameClient;
import org.emrgcore.gameserver.network.ServerPackets;

public class SellListProcure extends ServerPacket
{
	private final long _money;
	private final Map<Item, Long> _sellList = new HashMap<>();
	
	public SellListProcure(Player player, int castleId)
	{
		_money = player.getAdena();
		for (CropProcure c : CastleManorManager.getInstance().getCropProcure(castleId, false))
		{
			final Item item = player.getInventory().getItemByItemId(c.getId());
			if ((item != null) && (c.getAmount() > 0))
			{
				_sellList.put(item, c.getAmount());
			}
		}
	}
	
	@Override
	public void writeImpl(GameClient client, WritableBuffer buffer)
	{
		ServerPackets.SELL_LIST_PROCURE.writeId(this, buffer);
		buffer.writeLong(_money); // money
		buffer.writeInt(0); // lease ?
		buffer.writeShort(_sellList.size()); // list size
		for (Entry<Item, Long> entry : _sellList.entrySet())
		{
			final Item item = entry.getKey();
			buffer.writeShort(item.getTemplate().getType1());
			buffer.writeInt(item.getObjectId());
			buffer.writeInt(item.getDisplayId());
			buffer.writeLong(entry.getValue()); // count
			buffer.writeShort(item.getTemplate().getType2());
			buffer.writeShort(0); // unknown
			buffer.writeLong(0); // price, you should not get any adena for crops, only raw materials
		}
	}
}
