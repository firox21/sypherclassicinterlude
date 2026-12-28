package org.syphercore.gameserver.network.clientpackets;

import org.syphercore.gameserver.model.Party;
import org.syphercore.gameserver.model.actor.Player;

public class AnswerPartyLootModification extends ClientPacket
{
	public int _answer;
	
	@Override
	protected void readImpl()
	{
		_answer = readInt();
	}
	
	@Override
	protected void runImpl()
	{
		final Player player = getPlayer();
		if (player == null)
		{
			return;
		}
		
		final Party party = player.getParty();
		if (party != null)
		{
			party.answerLootChangeRequest(player, _answer == 1);
		}
	}
}
