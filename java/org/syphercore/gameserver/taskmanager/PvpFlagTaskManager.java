package org.syphercore.gameserver.taskmanager;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import org.syphercore.commons.threads.ThreadPool;
import org.syphercore.gameserver.model.actor.Player;

public class PvpFlagTaskManager implements Runnable
{
	private static final long PVP_FLAG_BLINK_MAX_DURATION = 20_000L;
	private static final long PVP_FLAG_BLINK_DURATION_DIVISOR = 3L;

	private static final Set<Player> PLAYERS = ConcurrentHashMap.newKeySet();
	private static boolean _working = false;
	
	protected PvpFlagTaskManager()
	{
		ThreadPool.schedulePriorityTaskAtFixedRate(this, 1000, 1000);
	}
	
	@Override
	public void run()
	{
		if (_working)
		{
			return;
		}
		_working = true;
		
		if (!PLAYERS.isEmpty())
		{
			final long currentTime = System.currentTimeMillis();
			for (Player player : PLAYERS)
			{
				if (currentTime > player.getPvpFlagLasts())
				{
					player.stopPvPFlag();
				}
				else if (currentTime > (player.getPvpFlagLasts() - getBlinkDuration(player.getPvpFlagDuration())))
				{
					player.updatePvPFlag(2);
				}
				else
				{
					player.updatePvPFlag(1);
				}
			}
		}
		
		_working = false;
	}
	
	public void add(Player player)
	{
		PLAYERS.add(player);
	}
	
	public void remove(Player player)
	{
		PLAYERS.remove(player);
	}

	private static long getBlinkDuration(long flagDuration)
	{
		if (flagDuration <= 0L)
		{
			return PVP_FLAG_BLINK_MAX_DURATION;
		}
		return Math.min(PVP_FLAG_BLINK_MAX_DURATION, flagDuration / PVP_FLAG_BLINK_DURATION_DIVISOR);
	}
	
	public static PvpFlagTaskManager getInstance()
	{
		return SingletonHolder.INSTANCE;
	}
	
	private static class SingletonHolder
	{
		protected static final PvpFlagTaskManager INSTANCE = new PvpFlagTaskManager();
	}
}
