package org.emrgcore.gameserver.model.actor.tasks.player;

import java.util.Objects;

import org.emrgcore.commons.threads.ThreadPool;
import org.emrgcore.gameserver.model.actor.Player;
import org.emrgcore.gameserver.model.actor.request.SayuneRequest;
import org.emrgcore.gameserver.model.zone.ZoneType;
import org.emrgcore.gameserver.network.serverpackets.sayune.ExNotifyFlyMoveStart;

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