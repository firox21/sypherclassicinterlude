package org.emrgcore.gameserver.network.clientpackets.settings;

import org.emrgcore.Config;
import org.emrgcore.gameserver.model.actor.Player;
import org.emrgcore.gameserver.network.clientpackets.ClientPacket;
import org.emrgcore.gameserver.network.serverpackets.settings.ExUISetting;

public class RequestKeyMapping extends ClientPacket
{
	@Override
	protected void readImpl()
	{
	}
	
	@Override
	protected void runImpl()
	{
		final Player player = getPlayer();
		if (player == null)
		{
			return;
		}
		
		if (Config.STORE_UI_SETTINGS)
		{
			player.sendPacket(new ExUISetting(player));
		}
	}
}
