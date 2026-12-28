package org.syphercore.gameserver.network.clientpackets;

import org.syphercore.gameserver.enums.Race;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.network.serverpackets.ExAlchemySkillList;

public class RequestAlchemySkillList extends ClientPacket
{
	@Override
	protected void readImpl()
	{
	}
	
	@Override
	protected void runImpl()
	{
		final Player player = getPlayer();
		if ((player == null) || (player.getRace() != Race.ERTHEIA))
		{
			return;
		}
		
		player.sendPacket(new ExAlchemySkillList(player));
	}
}
