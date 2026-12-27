package org.emrgcore.gameserver.model.actor.tasks.player;

import org.emrgcore.Config;
import org.emrgcore.gameserver.model.actor.Player;
import org.emrgcore.gameserver.network.SystemMessageId;
import org.emrgcore.gameserver.network.serverpackets.SystemMessage;

/**
 * Task dedicated to reward player with fame while standing on siege zone.
 */
public class FameTask implements Runnable
{
	private final Player _player;
	private final int _value;
	
	public FameTask(Player player, int value)
	{
		_player = player;
		_value = value;
	}
	
	@Override
	public void run()
	{
		if ((_player == null) || (_player.isDead() && !Config.FAME_FOR_DEAD_PLAYERS))
		{
			return;
		}
		if (((_player.getClient() == null) || _player.getClient().isDetached()) && !Config.OFFLINE_FAME)
		{
			return;
		}
		_player.setFame(_player.getFame() + _value);
		final SystemMessage sm = new SystemMessage(SystemMessageId.YOU_HAVE_ACQUIRED_S1_FAME);
		sm.addInt(_value);
		_player.sendPacket(sm);
		_player.updateUserInfo();
	}
}
