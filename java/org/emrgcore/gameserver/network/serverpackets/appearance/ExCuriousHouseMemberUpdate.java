package org.emrgcore.gameserver.network.serverpackets.appearance;

import org.emrgcore.commons.network.WritableBuffer;
import org.emrgcore.gameserver.model.actor.Player;
import org.emrgcore.gameserver.network.GameClient;
import org.emrgcore.gameserver.network.ServerPackets;
import org.emrgcore.gameserver.network.serverpackets.ServerPacket;

public class ExCuriousHouseMemberUpdate extends ServerPacket
{
	public int _objId;
	public int _maxHp;
	public int _maxCp;
	public int _currentHp;
	public int _currentCp;
	
	public ExCuriousHouseMemberUpdate(Player player)
	{
		_objId = player.getObjectId();
		_maxHp = player.getMaxHp();
		_maxCp = player.getMaxCp();
		_currentHp = (int) player.getCurrentHp();
		_currentCp = (int) player.getCurrentCp();
	}
	
	@Override
	public void writeImpl(GameClient client, WritableBuffer buffer)
	{
		ServerPackets.EX_CURIOUS_HOUSE_MEMBER_UPDATE.writeId(this, buffer);
		buffer.writeInt(_objId);
		buffer.writeInt(_maxHp);
		buffer.writeInt(_maxCp);
		buffer.writeInt(_currentHp);
		buffer.writeInt(_currentCp);
	}
}
