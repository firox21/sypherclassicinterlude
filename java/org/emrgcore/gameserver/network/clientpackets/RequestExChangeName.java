package org.emrgcore.gameserver.network.clientpackets;

import org.emrgcore.gameserver.network.PacketLogger;
import org.emrgcore.gameserver.network.serverpackets.ExNeedToChangeName;

/**
 * Reply for {@link ExNeedToChangeName}
 */
public class RequestExChangeName extends ClientPacket
{
	private String _newName;
	private int _type;
	private int _charSlot;
	
	@Override
	protected void readImpl()
	{
		_type = readInt();
		_newName = readString();
		_charSlot = readInt();
	}
	
	@Override
	protected void runImpl()
	{
		PacketLogger.info("Recieved " + getClass().getSimpleName() + " name: " + _newName + " type: " + _type + " CharSlot: " + _charSlot);
	}
}
