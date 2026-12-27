package org.emrgcore.gameserver.network.clientpackets;

import org.emrgcore.Config;
import org.emrgcore.gameserver.model.actor.Player;
import org.emrgcore.gameserver.model.zone.ZoneId;
import org.emrgcore.gameserver.network.SystemMessageId;
import org.emrgcore.gameserver.network.serverpackets.ExReplyPostItemList;

public class RequestPostItemList extends ClientPacket
{
	@Override
	protected void readImpl()
	{
	}
	
	@Override
	protected void runImpl()
	{
		if (!Config.ALLOW_MAIL || !Config.ALLOW_ATTACHMENTS)
		{
			return;
		}
		
		final Player player = getPlayer();
		if (player == null)
		{
			return;
		}
		
		if (!player.isInsideZone(ZoneId.PEACE))
		{
			player.sendPacket(SystemMessageId.YOU_CANNOT_RECEIVE_OR_SEND_MAIL_WITH_ATTACHED_ITEMS_IN_NON_PEACE_ZONE_REGIONS);
			return;
		}
		
		player.sendPacket(new ExReplyPostItemList(player));
	}
}
