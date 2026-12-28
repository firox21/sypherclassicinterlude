package org.syphercore.gameserver.model.actor.tasks.player;

import java.util.Objects;

import org.syphercore.commons.threads.ThreadPool;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.actor.request.SayuneRequest;
import org.syphercore.gameserver.model.zone.ZoneType;
import org.syphercore.gameserver.network.serverpackets.sayune.ExNotifyFlyMoveStart;

public class FlyMoveStartTask implements Runnable
{
	private final Player _player;
	private final ZoneType _zone;
	
	public FlyMoveStartTask(ZoneType zone, Player player)
	{
		Objects.requireNonNull(zone);
		Objects.requireNonNull(player);
		_player = player;
		_zone = zone;
	}
	
	@Override
	public void run()
	{
		if (!_zone.isCharacterInZone(_player))
		{
			return;
		}
		
		if (!_player.hasRequest(SayuneRequest.class))
		{
			_player.sendPacket(ExNotifyFlyMoveStart.STATIC_PACKET);
			ThreadPool.schedule(this, 1000);
		}
	}
}