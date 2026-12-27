package handlers.dailymissionhandlers;

import java.util.function.Consumer;

import org.emrgcore.gameserver.enums.DailyMissionStatus;
import org.emrgcore.gameserver.handler.AbstractDailyMissionHandler;
import org.emrgcore.gameserver.model.DailyMissionDataHolder;
import org.emrgcore.gameserver.model.DailyMissionPlayerEntry;
import org.emrgcore.gameserver.model.actor.Player;
import org.emrgcore.gameserver.model.events.Containers;
import org.emrgcore.gameserver.model.events.EventType;
import org.emrgcore.gameserver.model.events.impl.creature.player.OnPlayerClanCreate;
import org.emrgcore.gameserver.model.events.impl.creature.player.OnPlayerClanJoin;
import org.emrgcore.gameserver.model.events.listeners.ConsumerEventListener;

public class JoinClanDailyMissionHandler extends AbstractDailyMissionHandler
{
	public JoinClanDailyMissionHandler(DailyMissionDataHolder holder)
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
		Containers.Global().addListener(new ConsumerEventListener(this, EventType.ON_PLAYER_CLAN_JOIN, (Consumer<OnPlayerClanJoin>) this::onPlayerClanJoin, this));
		Containers.Global().addListener(new ConsumerEventListener(this, EventType.ON_PLAYER_CLAN_CREATE, (Consumer<OnPlayerClanCreate>) this::onPlayerClanCreate, this));
	}
	
	private void onPlayerClanJoin(OnPlayerClanJoin event)
	{
		final DailyMissionPlayerEntry missionData = getPlayerEntry(event.getClanMember().getPlayer().getObjectId(), true);
		processMission(missionData);
	}
	
	private void onPlayerClanCreate(OnPlayerClanCreate event)
	{
		final DailyMissionPlayerEntry missionData = getPlayerEntry(event.getPlayer().getObjectId(), true);
		processMission(missionData);
	}
	
	private void processMission(DailyMissionPlayerEntry missionData)
	{
		if (missionData.getProgress() == 1)
		{
			missionData.setStatus(DailyMissionStatus.COMPLETED);
		}
		else
		{
			missionData.setProgress(1);
			missionData.setStatus(DailyMissionStatus.AVAILABLE);
		}
		storePlayerEntry(missionData);
	}
}
