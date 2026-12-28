package org.syphercore.gameserver.model.actor.tasks.player;

import java.util.logging.Logger;

import org.syphercore.commons.util.Rnd;
import org.syphercore.gameserver.model.actor.Player;

/**
 * Task dedicated for looking for fishes.
 */
public class LookingForFishTask implements Runnable
{
	private final Player _player;
	private final boolean _isNoob;
	private final boolean _isUpperGrade;
	private final int _fishGroup;
	private final double _fishGutsCheck;
	private final long _endTaskTime;
	private static final Logger LOGGER = Logger.getLogger(LookingForFishTask.class.getName());
	
	public LookingForFishTask(Player player, int startCombatTime, double fishGutsCheck, int fishGroup, boolean isNoob, boolean isUpperGrade)
	{
		_player = player;
		_fishGutsCheck = fishGutsCheck;
		_endTaskTime = System.currentTimeMillis() + (startCombatTime * 1000) + 10000;
		_fishGroup = fishGroup;
		_isNoob = isNoob;
		_isUpperGrade = isUpperGrade;
	}
	
	@Override
	public void run()
	{
		try
		{
			if (_player != null)
			{
				if (System.currentTimeMillis() >= _endTaskTime)
				{
					_player.endFishing(false);
					return;
				}
				if (_fishGroup == -1)
				{
					return;
				}
				final int check = Rnd.get(100);
				if (_fishGutsCheck > check)
				{
					_player.stopLookingForFishTask();
					_player.startFishCombat(_isNoob, _isUpperGrade);
				}
			}
			else
			{
				LOGGER.warning("Player reference in LookingForFishTask is null.");
			}
		}
		catch (Exception e)
		{
			LOGGER.severe("Exception in LookingForFishTask: " + e.getMessage());
			for (StackTraceElement element : e.getStackTrace())
			{
				LOGGER.severe(element.toString());
			}
		}
	}
	
}
