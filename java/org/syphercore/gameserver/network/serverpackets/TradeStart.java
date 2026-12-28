package org.syphercore.gameserver.network.serverpackets;

import java.util.Collection;

import org.syphercore.Config;
import org.syphercore.commons.network.WritableBuffer;
import org.syphercore.gameserver.enums.PlayerCondOverride;
import org.syphercore.gameserver.instancemanager.MentorManager;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.item.instance.Item;
import org.syphercore.gameserver.network.GameClient;
import org.syphercore.gameserver.network.ServerPackets;

public class TradeStart extends AbstractItemPacket
{
	private final Player _player;
	private final Player _partner;
	private final Collection<Item> _itemList;
	private int _mask = 0;
	
	public TradeStart(Player player)
	{
		_player = player;
		_partner = player.getActiveTradeList().getPartner();
		_itemList = _player.getInventory().getAvailableItems(true, (_player.canOverrideCond(PlayerCondOverride.ITEM_CONDITIONS) && Config.GM_TRADE_RESTRICTED_ITEMS), false);
		if (_partner != null)
		{
			if (player.getFriendList().contains(_partner.getObjectId()))
			{
				_mask |= 0x01;
			}
			if ((player.getClanId() > 0) && (_partner.getClanId() == _partner.getClanId()))
			{
				_mask |= 0x02;
			}
			if ((MentorManager.getInstance().getMentee(player.getObjectId(), _partner.getObjectId()) != null) || (MentorManager.getInstance().getMentee(_partner.getObjectId(), player.getObjectId()) != null))
			{
				_mask |= 0x04;
			}
			if ((player.getAllyId() > 0) && (player.getAllyId() == _partner.getAllyId()))
			{
				_mask |= 0x08;
			}
			// Does not shows level
			if (_partner.isGM())
			{
				_mask |= 0x10;
			}
		}
	}
	
	@Override
	public void writeImpl(GameClient client, WritableBuffer buffer)
	{
		if ((_player.getActiveTradeList() == null) || (_partner == null))
		{
			return;
		}
		
		ServerPackets.TRADE_START.writeId(this, buffer);
		buffer.writeInt(_partner.getObjectId());
		buffer.writeByte(_mask); // some kind of mask
		if ((_mask & 0x10) == 0)
		{
			buffer.writeByte(_partner.getLevel());
		}
		buffer.writeShort(_itemList.size());
		for (Item item : _itemList)
		{
			writeItem(item, buffer);
		}
	}
}
