package handlers.dailymissionhandlers;

import org.emrgcore.gameserver.data.sql.ClanTable;
import org.emrgcore.gameserver.enums.DailyMissionStatus;
import org.emrgcore.gameserver.handler.AbstractDailyMissionHandler;
import org.emrgcore.gameserver.model.DailyMissionDataHolder;
import org.emrgcore.gameserver.model.DailyMissionPlayerEntry;
import org.emrgcore.gameserver.model.SiegeClan;
import org.emrgcore.gameserver.model.actor.Player;
import org.emrgcore.gameserver.model.clan.Clan;
import org.emrgcore.gameserver.model.events.Containers;
import org.emrgcore.gameserver.model.events.EventType;
import org.emrgcore.gameserver.model.events.impl.sieges.OnCastleSiegeStart;
import org.emrgcore.gameserver.model.events.listeners.ConsumerEventListener;

public class SiegeDailyMissionHandler extends AbstractDailyMissionHandler
{
	private final int _minLevel;
	private final int _maxLevel;
	
	public SiegeDailyMissionHandler(DailyMissionDataHolder holder)
	{
		super(holder);
		_minLevel = holder.getParams().getInt("minLevel", 0);
		_maxLevel = holder.getParams().getInt("maxLevel", Byte.MAX_VALUE);
	}
	
	@Override
	public void init()
	{
		Containers.Global().addListener(new ConsumerEventListener(this, EventType.ON_CASTLE_SIEGE_START, (OnCastleSiegeStart event) -> onSiegeStart(event), this));
	}
	
	@Override
	public boolean isAvailable(Player player)
	{
		final DailyMissionPlayerEntry entry = getPlayerEntry(player.getObjectId(), false);
		if (entry != null)
		{
			switch (entry.getStatus())
			{
				case AVAILABLE:
				{
					return true;
				}
			}
		}
		return false;
	}
	
	private void onSiegeStart(OnCastleSiegeStart event)
	{
		event.getSiege().getAttackerClans().forEach(this::processSiegeClan);
		event.getSiege().getDefenderClans().forEach(this::processSiegeClan);
	}
	
	private void processSiegeClan(SiegeClan siegeClan)
	{
		final Clan clan = ClanTable.getInstance().getClan(siegeClan.getClanId());
		if (clan != null)
		{
			clan.getOnlineMembers(0).forEach(player ->
			{
				if ((player.getLevel() < _minLevel) || (player.getLevel() > _maxLevel))
				{
					return;
				}
				
				final DailyMissionPlayerEntry entry = getPlayerEntry(player.getObjectId(), true);
				entry.setStatus(DailyMissionStatus.AVAILABLE);
				storePlayerEntry(entry);
			});
		}
	}
}
