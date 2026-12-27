package org.emrgcore.gameserver.model.events.impl.creature.player;

import org.emrgcore.gameserver.model.clan.Clan;
import org.emrgcore.gameserver.model.clan.ClanMember;
import org.emrgcore.gameserver.model.events.EventType;
import org.emrgcore.gameserver.model.events.impl.IBaseEvent;

public class OnPlayerClanDestroy implements IBaseEvent
{
	private final ClanMember _clanMember;
	private final Clan _clan;
	
	public OnPlayerClanDestroy(ClanMember clanMember, Clan clan)
	{
		_clanMember = clanMember;
		_clan = clan;
	}
	
	public ClanMember getClanMember()
	{
		return _clanMember;
	}
	
	public Clan getClan()
	{
		return _clan;
	}
	
	@Override
	public EventType getType()
	{
		return EventType.ON_PLAYER_CLAN_DESTROY;
	}
}
