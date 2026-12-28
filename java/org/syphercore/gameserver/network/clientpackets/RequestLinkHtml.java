package org.syphercore.gameserver.network.clientpackets;

import org.syphercore.gameserver.model.actor.Npc;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.network.PacketLogger;
import org.syphercore.gameserver.network.serverpackets.NpcHtmlMessage;
import org.syphercore.gameserver.util.Util;

/**
 * Lets drink to code!
 */
public class RequestLinkHtml extends ClientPacket
{
	private String _link;
	
	@Override
	protected void readImpl()
	{
		_link = readString();
	}
	
	@Override
	protected void runImpl()
	{
		final Player player = getPlayer();
		if (player == null)
		{
			return;
		}
		
		if (_link.isEmpty())
		{
			PacketLogger.warning(player + " sent empty html link!");
			return;
		}
		
		if (_link.contains(".."))
		{
			PacketLogger.warning(player + " sent invalid html link: link " + _link);
			return;
		}
		
		final int htmlObjectId = player.validateHtmlAction("link " + _link);
		if (htmlObjectId == -1)
		{
			PacketLogger.warning(player + " sent non cached html link: link " + _link);
			return;
		}
		
		if ((htmlObjectId > 0) && !Util.isInsideRangeOfObjectId(player, htmlObjectId, Npc.INTERACTION_DISTANCE))
		{
			// No logging here, this could be a common case
			return;
		}
		
		final String filename = "data/html/" + _link;
		final NpcHtmlMessage msg = new NpcHtmlMessage(htmlObjectId);
		msg.setFile(player, filename);
		player.sendPacket(msg);
	}
}
