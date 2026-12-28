package org.syphercore.gameserver.network.serverpackets;

import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.TimeUnit;

import org.syphercore.commons.network.WritableBuffer;
import org.syphercore.gameserver.instancemanager.InstanceManager;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.instancezone.Instance;
import org.syphercore.gameserver.network.GameClient;
import org.syphercore.gameserver.network.ServerPackets;

public class ExInzoneWaiting extends ServerPacket
{
	private final int _currentTemplateId;
	private final Map<Integer, Long> _instanceTimes;
	private final boolean _hide;
	
	public ExInzoneWaiting(Player player, boolean hide)
	{
		final Instance instance = InstanceManager.getInstance().getPlayerInstance(player, false);
		_currentTemplateId = ((instance != null) && (instance.getTemplateId() >= 0)) ? instance.getTemplateId() : -1;
		_instanceTimes = InstanceManager.getInstance().getAllInstanceTimes(player);
		_hide = hide;
	}
	
	@Override
	public void writeImpl(GameClient client, WritableBuffer buffer)
	{
		ServerPackets.EX_INZONE_WAITING_INFO.writeId(this, buffer);
		buffer.writeByte(!_hide); // Grand Crusade
		buffer.writeInt(_currentTemplateId);
		buffer.writeInt(_instanceTimes.size());
		for (Entry<Integer, Long> entry : _instanceTimes.entrySet())
		{
			final long instanceTime = TimeUnit.MILLISECONDS.toSeconds(entry.getValue() - System.currentTimeMillis());
			buffer.writeInt(entry.getKey());
			buffer.writeInt((int) instanceTime);
		}
	}
}
