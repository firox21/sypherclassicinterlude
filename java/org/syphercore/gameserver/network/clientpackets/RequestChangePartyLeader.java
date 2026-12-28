package org.syphercore.gameserver.network.clientpackets;

import org.syphercore.gameserver.model.Party;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.network.SystemMessageId;

/**
 * This packet is received from client when a party leader requests to change the leadership to another player in his party.
 */
public class RequestChangePartyLeader extends ClientPacket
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
		final Player player = getPlayer();
		if (player == null)
		{
			return;
		}
		
		final Party party = player.getParty();
		if (party != null)
		{
			final Player newLeader = party.getPlayerByName(_name);
			if (party.isLeader(player))
			{
				if ((newLeader != null) && party.getMembers().contains(newLeader))
				{
					party.changePartyLeader(_name);
				}
				else
				{
					player.sendPacket(SystemMessageId.YOU_MAY_ONLY_TRANSFER_PARTY_LEADERSHIP_TO_ANOTHER_MEMBER_OF_THE_PARTY);
				}
			}
			else if ((newLeader != null) && party.getMembers().contains(newLeader))
			{
				player.sendPacket(SystemMessageId.ONLY_THE_LEADER_OF_THE_PARTY_CAN_TRANSFER_PARTY_LEADERSHIP_TO_ANOTHER_PLAYER);
			}
		}
	}
}