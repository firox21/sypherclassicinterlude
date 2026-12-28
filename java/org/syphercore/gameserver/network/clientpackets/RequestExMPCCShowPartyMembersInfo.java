package org.syphercore.gameserver.network.clientpackets;

import org.syphercore.gameserver.model.World;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.network.serverpackets.ExMPCCShowPartyMemberInfo;

/**
 * Format:(ch) d
 */
public class RequestExMPCCShowPartyMembersInfo extends ClientPacket
{
	private int _partyLeaderId;
	
	@Override
	protected void readImpl()
	{
		_partyLeaderId = readInt();
	}
	
	@Override
	protected void runImpl()
	{
		final Player player = getPlayer();
		if (player == null)
		{
			return;
		}
		
		final Player target = World.getInstance().getPlayer(_partyLeaderId);
		if ((target != null) && (target.getParty() != null))
		{
			player.sendPacket(new ExMPCCShowPartyMemberInfo(target.getParty()));
		}
	}
}
