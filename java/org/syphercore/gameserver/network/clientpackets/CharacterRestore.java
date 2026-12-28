package org.syphercore.gameserver.network.clientpackets;

import org.syphercore.gameserver.model.CharSelectInfoPackage;
import org.syphercore.gameserver.model.events.EventDispatcher;
import org.syphercore.gameserver.model.events.EventType;
import org.syphercore.gameserver.model.events.impl.creature.player.OnPlayerRestore;
import org.syphercore.gameserver.network.GameClient;
import org.syphercore.gameserver.network.serverpackets.CharSelectionInfo;

public class CharacterRestore extends ClientPacket
{
	// cd
	private int _charSlot;
	
	@Override
	protected void readImpl()
	{
		_charSlot = readInt();
	}
	
	@Override
	protected void runImpl()
	{
		final GameClient client = getClient();
		if (!client.getFloodProtectors().canSelectCharacter())
		{
			return;
		}
		
		client.restore(_charSlot);
		final CharSelectionInfo cl = new CharSelectionInfo(client.getAccountName(), client.getSessionId().playOkID1, 0);
		client.sendPacket(cl);
		client.setCharSelection(cl.getCharInfo());
		
		if (EventDispatcher.getInstance().hasListener(EventType.ON_PLAYER_RESTORE))
		{
			final CharSelectInfoPackage charInfo = client.getCharSelection(_charSlot);
			EventDispatcher.getInstance().notifyEvent(new OnPlayerRestore(charInfo.getObjectId(), charInfo.getName(), client));
		}
	}
}
