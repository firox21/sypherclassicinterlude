package org.syphercore.gameserver.network.clientpackets;

import org.syphercore.gameserver.handler.CommunityBoardHandler;
import org.syphercore.gameserver.model.actor.Player;

/**
 * RequestBBSwrite client packet implementation.
 */
public class RequestBBSwrite extends ClientPacket
{
	private String _url;
	private String _arg1;
	private String _arg2;
	private String _arg3;
	private String _arg4;
	private String _arg5;
	
	@Override
	protected void readImpl()
	{
		_url = readString();
		_arg1 = readString();
		_arg2 = readString();
		_arg3 = readString();
		_arg4 = readString();
		_arg5 = readString();
	}
	
	@Override
	protected void runImpl()
	{
		final Player player = getPlayer();
		if (player == null)
		{
			return;
		}
		
		CommunityBoardHandler.getInstance().handleWriteCommand(player, _url, _arg1, _arg2, _arg3, _arg4, _arg5);
	}
}