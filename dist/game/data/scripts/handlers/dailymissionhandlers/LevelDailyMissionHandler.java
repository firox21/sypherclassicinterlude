package handlers.dailymissionhandlers;

import org.syphercore.gameserver.enums.DailyMissionStatus;
import org.syphercore.gameserver.handler.AbstractDailyMissionHandler;
import org.syphercore.gameserver.model.DailyMissionDataHolder;
import org.syphercore.gameserver.model.DailyMissionPlayerEntry;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.events.Containers;
import org.syphercore.gameserver.model.events.EventType;
import org.syphercore.gameserver.model.events.impl.creature.player.OnPlayerLevelChanged;
import org.syphercore.gameserver.model.events.listeners.ConsumerEventListener;

public class LevelDailyMissionHandler extends AbstractDailyMissionHandler
{
	private final int _level;
	private final boolean _dualclass;
	
	public LevelDailyMissionHandler(DailyMissionDataHolder holder)
	{
		super(holder);
		_level = holder.getParams().getInt("minLevel");
		_dualclass = holder.getParams().getBoolean("dualclass", false);
	}
	
	@Override
	public void init()
	{
		Containers.Players().addListener(new ConsumerEventListener(this, EventType.ON_PLAYER_LEVEL_CHANGED, (OnPlayerLevelChanged event) -> onPlayerLevelChanged(event), this));
	}
	
	@Override
	public boolean isAvailable(Player player)
	{
		final DailyMissionPlayerEntry entry = getPlayerEntry(player.getObjectId(), false);
		if (entry != null)
		{
			switch (entry.getStatus())
			{
				case NOT_AVAILABLE:
				{
					if ((player.getLevel() >= _level) && (player.isDualClassActive() == _dualclass))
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
	
	@Override
	public void reset()
	{
		// Level rewards doesn't reset daily
	}
	
	@Override
	public int getProgress(Player player)
	{
		return _level;
	}
	
	private void onPlayerLevelChanged(OnPlayerLevelChanged event)
	{
		final Player player = event.getPlayer();
		if ((player.getLevel() >= _level) && (player.isDualClassActive() == _dualclass))
		{
			final DailyMissionPlayerEntry entry = getPlayerEntry(player.getObjectId(), true);
			if (entry.getStatus() == DailyMissionStatus.NOT_AVAILABLE)
			{
				entry.setStatus(DailyMissionStatus.AVAILABLE);
				storePlayerEntry(entry);
			}
		}
	}
}
