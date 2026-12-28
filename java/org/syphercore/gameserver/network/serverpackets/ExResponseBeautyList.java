package org.syphercore.gameserver.network.serverpackets;

import java.util.Map;

import org.syphercore.commons.network.WritableBuffer;
import org.syphercore.gameserver.data.xml.BeautyShopData;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.actor.appearance.PlayerAppearance;
import org.syphercore.gameserver.model.beautyshop.BeautyItem;
import org.syphercore.gameserver.network.GameClient;
import org.syphercore.gameserver.network.ServerPackets;

public class ExResponseBeautyList extends ServerPacket
{
	public static final int SHOW_FACESHAPE = 1;
	public static final int SHOW_HAIRSTYLE = 0;
	
	private final Player _player;
	private final int _type;
	private final Map<Integer, BeautyItem> _beautyItem;
	
	public ExResponseBeautyList(Player player, int type)
	{
		_player = player;
		_type = type;
		
		final PlayerAppearance appearance = player.getAppearance();
		if (type == SHOW_HAIRSTYLE)
		{
			_beautyItem = BeautyShopData.getInstance().getBeautyData(player.getRace(), appearance.getSexType()).getHairList();
		}
		else
		{
			_beautyItem = BeautyShopData.getInstance().getBeautyData(player.getRace(), appearance.getSexType()).getFaceList();
		}
	}
	
	@Override
	public void writeImpl(GameClient client, WritableBuffer buffer)
	{
		ServerPackets.EX_RESPONSE_BEAUTY_LIST.writeId(this, buffer);
		buffer.writeLong(_player.getAdena());
		buffer.writeLong(_player.getBeautyTickets());
		buffer.writeInt(_type);
		buffer.writeInt(_beautyItem.size());
		for (BeautyItem item : _beautyItem.values())
		{
			buffer.writeInt(item.getId());
			buffer.writeInt(1); // Limit
		}
		buffer.writeInt(0);
	}
}
