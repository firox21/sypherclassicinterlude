package org.emrgcore.gameserver.network.loginserverpackets.login;

import org.emrgcore.commons.network.base.BaseReadablePacket;
import org.emrgcore.gameserver.model.World;
import org.emrgcore.gameserver.model.actor.Player;

public class ChangePasswordResponse extends BaseReadablePacket
{
	public ChangePasswordResponse(byte[] decrypt)
	{
		super(decrypt);
		readByte(); // Packet id, it is already processed.
		
		// boolean isSuccessful = readByte() > 0;
		final String character = readString();
		final String msgToSend = readString();
		final Player player = World.getInstance().getPlayer(character);
		if (player != null)
		{
			player.sendMessage(msgToSend);
		}
	}
}