package org.emrgcore.gameserver.network.clientpackets;

import org.emrgcore.Config;
import org.emrgcore.gameserver.model.actor.Player;
import org.emrgcore.gameserver.network.serverpackets.ExConfirmAddingContact;

/**
 * Format: (ch)S S: Character Name
 */
public class RequestExAddContactToContactList extends ClientPacket
{
	private String _name;
	
	@Override
	protected void readImpl()
	{
		_name = readString();
	}
	
	@Override
	protected void runImpl()
	{
		if (!Config.ALLOW_MAIL)
		{
			return;
		}
		
		if (_name == null)
		{
			return;
		}
		
		final Player player = getPlayer();
		if (player == null)
		{
			return;
		}
		
		final boolean charAdded = player.getContactList().add(_name);
		player.sendPacket(new ExConfirmAddingContact(_name, charAdded));
	}
}
