package org.emrgcore.gameserver.network.clientpackets;

import org.emrgcore.gameserver.enums.Race;
import org.emrgcore.gameserver.model.actor.Player;
import org.emrgcore.gameserver.network.serverpackets.ExAlchemySkillList;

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
