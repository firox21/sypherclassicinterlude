package org.syphercore.gameserver.network.clientpackets;

import org.syphercore.gameserver.model.actor.Player;

/**
 * Format:(ch) dddd
 * 
 */
public class RequestRefine extends AbstractRefinePacket {
	private int _targetItemObjId;
	private int _mineralItemObjId;
	private int _feeItemObjId;
	private long _feeCount;

	protected @Override void readImpl() {
		_targetItemObjId = readInt();
		_mineralItemObjId = readInt();
		_feeItemObjId = readInt();
		_feeCount = readLong();
	}

	protected @Override void runImpl() {
		final Player player = getPlayer();
		if (player == null)
			return;
		doAugment(player, _targetItemObjId, _mineralItemObjId, _feeItemObjId, _feeCount, true);
	}
}