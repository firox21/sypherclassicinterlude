package org.emrgcore.gameserver.network.clientpackets;

import org.emrgcore.gameserver.model.actor.Player;
import org.emrgcore.gameserver.network.serverpackets.ShowMiniMap;

/**
 * sample format d
 * 
 */
public class RequestShowMiniMap extends ClientPacket {
	protected @Override void readImpl() {
	}

	protected @Override void runImpl() {
		final Player player = getPlayer();
		if (player == null)
			return;
		player.sendPacket(new ShowMiniMap(1665));
	}
}