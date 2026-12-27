package org.emrgcore.gameserver.network.serverpackets;

import org.emrgcore.Config;
import org.emrgcore.commons.network.WritableBuffer;
import org.emrgcore.gameserver.model.actor.Player;
import org.emrgcore.gameserver.network.GameClient;
import org.emrgcore.gameserver.network.ServerPackets;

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
