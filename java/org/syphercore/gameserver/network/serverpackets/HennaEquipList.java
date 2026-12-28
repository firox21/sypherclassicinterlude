package org.syphercore.gameserver.network.serverpackets;

import java.util.List;

import org.syphercore.commons.network.WritableBuffer;
import org.syphercore.gameserver.data.xml.HennaData;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.item.Henna;
import org.syphercore.gameserver.network.GameClient;
import org.syphercore.gameserver.network.ServerPackets;

public class HennaEquipList extends ServerPacket
{
	private final Player _player;
	private final List<Henna> _hennaEquipList;
	
	public HennaEquipList(Player player)
	{
		_player = player;
		_hennaEquipList = HennaData.getInstance().getHennaList(player.getClassId());
	}
	
	public HennaEquipList(Player player, List<Henna> list)
	{
		_player = player;
		_hennaEquipList = list;
	}
	
	@Override
	public void writeImpl(GameClient client, WritableBuffer buffer)
	{
		ServerPackets.HENNA_EQUIP_LIST.writeId(this, buffer);
		buffer.writeLong(_player.getAdena()); // activeChar current amount of Adena
		buffer.writeInt(3); // available equip slot
		buffer.writeInt(_hennaEquipList.size());
		for (Henna henna : _hennaEquipList)
		{
			// Player must have at least one dye in inventory
			// to be able to see the Henna that can be applied with it.
			if ((_player.getInventory().getItemByItemId(henna.getDyeItemId())) != null)
			{
				buffer.writeInt(henna.getDyeId()); // dye Id
				buffer.writeInt(henna.getDyeItemId()); // item Id of the dye
				buffer.writeLong(henna.getWearCount()); // amount of dyes required
				buffer.writeLong(henna.getWearFee()); // amount of Adena required
				buffer.writeInt(henna.isAllowedClass(_player.getClassId())); // meet the requirement or not
			}
		}
	}
}
