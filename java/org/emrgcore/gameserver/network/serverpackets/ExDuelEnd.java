package org.emrgcore.gameserver.network.serverpackets;

import org.emrgcore.commons.network.WritableBuffer;
import org.emrgcore.gameserver.network.GameClient;
import org.emrgcore.gameserver.network.ServerPackets;

public class ExDuelEnd extends ServerPacket
{
	public static final ExDuelEnd PLAYER_DUEL = new ExDuelEnd(false);
	public static final ExDuelEnd PARTY_DUEL = new ExDuelEnd(true);
	
	private final boolean _partyDuel;
	
	public ExDuelEnd(boolean isPartyDuel)
	{
		_partyDuel = isPartyDuel;
	}
	
	@Override
	public void writeImpl(GameClient client, WritableBuffer buffer)
	{
		ServerPackets.EX_DUEL_END.writeId(this, buffer);
		buffer.writeInt(_partyDuel);
	}
}
