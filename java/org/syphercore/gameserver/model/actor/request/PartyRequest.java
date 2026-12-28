package org.syphercore.gameserver.model.actor.request;

import java.util.Objects;

import org.syphercore.gameserver.model.Party;
import org.syphercore.gameserver.model.actor.Player;

public class PartyRequest extends AbstractRequest
{
	private final Player _targetPlayer;
	private final Party _party;
	
	public PartyRequest(Player player, Player targetPlayer, Party party)
	{
		super(player);
		Objects.requireNonNull(targetPlayer);
		Objects.requireNonNull(party);
		_targetPlayer = targetPlayer;
		_party = party;
	}
	
	public Player getTargetPlayer()
	{
		return _targetPlayer;
	}
	
	public Party getParty()
	{
		return _party;
	}
	
	@Override
	public boolean isUsing(int objectId)
	{
		return false;
	}
	
	@Override
	public void onTimeout()
	{
		super.onTimeout();
		getPlayer().removeRequest(getClass());
		_targetPlayer.removeRequest(getClass());
	}
}
