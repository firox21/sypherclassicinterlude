package handlers.dailymissionhandlers;

import java.util.Calendar;

import org.syphercore.gameserver.enums.DailyMissionStatus;
import org.syphercore.gameserver.handler.AbstractDailyMissionHandler;
import org.syphercore.gameserver.model.DailyMissionDataHolder;
import org.syphercore.gameserver.model.DailyMissionPlayerEntry;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.events.Containers;
import org.syphercore.gameserver.model.events.EventType;
import org.syphercore.gameserver.model.events.impl.creature.player.OnPlayerLogin;
import org.syphercore.gameserver.model.events.listeners.ConsumerEventListener;

public class LoginWeekendDailyMissionHandler extends AbstractDailyMissionHandler
{
	public LoginWeekendDailyMissionHandler(DailyMissionDataHolder holder)
	{
		super(holder);
	}
	
	@Override
	public boolean isAvailable(Player player)
	{
		final DailyMissionPlayerEntry entry = getPlayerEntry(player.getObjectId(), false);
		return (entry != null) && (entry.getStatus() == DailyMissionStatus.AVAILABLE);
	}
	
	@Override
	public void init()
	{
		Containers.Global().addListener(new ConsumerEventListener(this, EventType.ON_PLAYER_LOGIN, (OnPlayerLogin event) -> onPlayerLogin(event), this));
	}
	
	private void onPlayerLogin(OnPlayerLogin event)
	{
		final DailyMissionPlayerEntry entry = getPlayerEntry(event.getPlayer().getObjectId(), true);
		if (entry.getStatus() != DailyMissionStatus.COMPLETED)
		{
			final int currentDay = Calendar.getInstance().get(Calendar.DAY_OF_WEEK);
			if (((currentDay == Calendar.SATURDAY) || (currentDay == Calendar.SUNDAY) || (currentDay == Calendar.MONDAY)) //
				&& (Calendar.getInstance().get(Calendar.HOUR_OF_DAY) < 6) && (Calendar.getInstance().get(Calendar.MINUTE) < 30))
			{
				entry.setProgress(1);
				entry.setStatus(DailyMissionStatus.AVAILABLE);
			}
		}
		storePlayerEntry(entry);
	}
}