package org.syphercore.gameserver.network.clientpackets.friend;

import java.util.logging.Logger;

import org.syphercore.Config;
import org.syphercore.gameserver.model.World;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.network.SystemMessageId;
import org.syphercore.gameserver.network.clientpackets.ClientPacket;
import org.syphercore.gameserver.network.serverpackets.L2FriendSay;

/**
 * Recieve Private (Friend) Message - 0xCC Format: c SS S: Message S: Receiving Player
 */
public class RequestSendFriendMsg extends ClientPacket
{
	private static Logger LOGGER_CHAT = Logger.getLogger("chat");
	
	private String _message;
	private String _reciever;
	
	@Override
	protected void readImpl()
	{
		_message = readString();
		_reciever = readString();
	}
	
	@Override
	protected void runImpl()
	{
		final Player player = getPlayer();
		if (player == null)
		{
			return;
		}
		
		if ((_message == null) || _message.isEmpty() || (_message.length() > 300))
		{
			return;
		}
		
		final Player targetPlayer = World.getInstance().getPlayer(_reciever);
		if ((targetPlayer == null) || !targetPlayer.getFriendList().contains(player.getObjectId()))
		{
			player.sendPacket(SystemMessageId.THAT_PLAYER_IS_NOT_ONLINE);
			return;
		}
		
		if (Config.LOG_CHAT)
		{
			final StringBuilder sb = new StringBuilder();
			sb.append("PRIV_MSG [");
			sb.append(player);
			sb.append(" to ");
			sb.append(targetPlayer);
			sb.append("] ");
			sb.append(_message);
			LOGGER_CHAT.info(sb.toString());
		}
		
		targetPlayer.sendPacket(new L2FriendSay(player.getName(), _reciever, _message));
	}
}
