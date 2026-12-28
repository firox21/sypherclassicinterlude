package org.syphercore.gameserver.network.serverpackets;

import org.syphercore.Config;
import org.syphercore.commons.network.WritableBuffer;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.network.GameClient;
import org.syphercore.gameserver.network.ServerPackets;

public class ExWorldChatCnt extends ServerPacket
{
	private final int _points;
	
	public ExWorldChatCnt(Player player)
	{
		_points = (player.getLevel() < Config.WORLD_CHAT_MIN_LEVEL) || (Config.VIP_SYSTEM_ENABLED && (player.getVipTier() <= 0)) ? 0 : Math.max(player.getWorldChatPoints() - player.getWorldChatUsed(), 0);
	}
	
	@Override
	public void writeImpl(GameClient client, WritableBuffer buffer)
	{
		ServerPackets.EX_WORLD_CHAT_CNT.writeId(this, buffer);
		buffer.writeInt(_points);
	}
}
