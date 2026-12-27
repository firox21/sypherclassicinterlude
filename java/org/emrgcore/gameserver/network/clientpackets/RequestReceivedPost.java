package org.emrgcore.gameserver.network.clientpackets;

import org.emrgcore.Config;
import org.emrgcore.gameserver.instancemanager.MailManager;
import org.emrgcore.gameserver.model.Message;
import org.emrgcore.gameserver.model.actor.Player;
import org.emrgcore.gameserver.model.zone.ZoneId;
import org.emrgcore.gameserver.network.SystemMessageId;
import org.emrgcore.gameserver.network.serverpackets.ExChangePostState;
import org.emrgcore.gameserver.network.serverpackets.ExReplyReceivedPost;
import org.emrgcore.gameserver.util.Util;

public class RequestReceivedPost extends ClientPacket
{
	private int _msgId;
	
	@Override
	protected void readImpl()
	{
		_msgId = readInt();
	}
	
	@Override
	protected void runImpl()
	{
		final Player player = getPlayer();
		if ((player == null) || !Config.ALLOW_MAIL)
		{
			return;
		}
		
		final Message msg = MailManager.getInstance().getMessage(_msgId);
		if (msg == null)
		{
			return;
		}
		
		if (!player.isInsideZone(ZoneId.PEACE) && msg.hasAttachments())
		{
			player.sendPacket(SystemMessageId.YOU_CANNOT_RECEIVE_OR_SEND_MAIL_WITH_ATTACHED_ITEMS_IN_NON_PEACE_ZONE_REGIONS);
			return;
		}
		
		if (msg.getReceiverId() != player.getObjectId())
		{
			Util.handleIllegalPlayerAction(player, player + " tried to receive not own post!", Config.DEFAULT_PUNISH);
			return;
		}
		
		if (msg.isDeletedByReceiver())
		{
			return;
		}
		
		player.sendPacket(new ExReplyReceivedPost(msg));
		player.sendPacket(new ExChangePostState(true, _msgId, Message.READED));
		msg.markAsRead();
	}
}
