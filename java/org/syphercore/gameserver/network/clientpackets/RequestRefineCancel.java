package org.syphercore.gameserver.network.clientpackets;

import org.syphercore.gameserver.model.actor.Player;

/**
 * Format(ch) d
 * 
 */
public class RequestRefineCancel extends AbstractRefinePacket {
	private int _targetItemObjId;

	protected @Override void readImpl() {
		_targetItemObjId = readInt();
	}

	protected @Override void runImpl() {
		final Player player = getPlayer();
		if (player == null)
			return;
		removeAugment(player,_targetItemObjId, true);
	}
}