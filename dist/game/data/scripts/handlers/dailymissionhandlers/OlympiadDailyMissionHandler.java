package handlers.dailymissionhandlers;

import org.syphercore.gameserver.enums.DailyMissionStatus;
import org.syphercore.gameserver.handler.AbstractDailyMissionHandler;
import org.syphercore.gameserver.model.DailyMissionDataHolder;
import org.syphercore.gameserver.model.DailyMissionPlayerEntry;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.events.Containers;
import org.syphercore.gameserver.model.events.EventType;
import org.syphercore.gameserver.model.events.impl.olympiad.OnOlympiadMatchResult;
import org.syphercore.gameserver.model.events.listeners.ConsumerEventListener;

public class OlympiadDailyMissionHandler extends AbstractDailyMissionHandler
{
	private final int _minLevel;
	private final int _amount;
	private final boolean _winOnly;
	
	public OlympiadDailyMissionHandler(DailyMissionDataHolder holder)
	{
		super(holder);
		_minLevel = holder.getParams().getInt("minLevel", 0);
		_amount = holder.getRequiredCompletions();
		_winOnly = holder.getParams().getBoolean("winOnly", false);
	}
	
	@Override
	public void init()
	{
		Containers.Global().addListener(new ConsumerEventListener(this, EventType.ON_OLYMPIAD_MATCH_RESULT, (OnOlympiadMatchResult event) -> onOlympiadMatchResult(event), this));
	}
	
	@Override
	public boolean isAvailable(Player player)
	{
		final DailyMissionPlayerEntry entry = getPlayerEntry(player.getObjectId(), false);
		if (entry != null)
		{
			switch (entry.getStatus())
			{
				case NOT_AVAILABLE: // Initial state
				{
					if ((entry.getProgress() >= _amount) && (player.getLevel() >= _minLevel))
					{
						entry.setStatus(DailyMissionStatus.AVAILABLE);
						storePlayerEntry(entry);
					}
					break;
				}
				case AVAILABLE:
				{
					return true;
				}
			}
		}
		return false;
	}
	
	private void onOlympiadMatchResult(OnOlympiadMatchResult event)
	{
		if (event.getWinner() != null)
		{
			final DailyMissionPlayerEntry winnerEntry = getPlayerEntry(event.getWinner().getObjectId(), true);
			if (winnerEntry.getStatus() == DailyMissionStatus.NOT_AVAILABLE)
			{
				if (winnerEntry.increaseProgress() >= _amount)
				{
					winnerEntry.setStatus(DailyMissionStatus.AVAILABLE);
				}
				storePlayerEntry(winnerEntry);
			}
		}
		
		if (!_winOnly && (event.getLoser() != null))
		{
			final DailyMissionPlayerEntry loseEntry = getPlayerEntry(event.getLoser().getObjectId(), true);
			if (loseEntry.getStatus() == DailyMissionStatus.NOT_AVAILABLE)
			{
				if (loseEntry.increaseProgress() >= _amount)
				{
					loseEntry.setStatus(DailyMissionStatus.AVAILABLE);
				}
				storePlayerEntry(loseEntry);
			}
		}
	}
}
