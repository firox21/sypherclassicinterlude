package org.syphercore.gameserver.network.clientpackets;

import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.events.EventDispatcher;
import org.syphercore.gameserver.model.events.EventType;
import org.syphercore.gameserver.model.events.impl.creature.player.OnPlayerChangeToAwakenedClass;
import org.syphercore.gameserver.network.serverpackets.ActionFailed;

public class RequestChangeToAwakenedClass extends ClientPacket
{
	private boolean _change;
	
	@Override
	protected void readImpl()
	{
		_change = readInt() == 1;
	}
	
	@Override
	protected void runImpl()
	{
		final Player player = getPlayer();
		if (player == null)
		{
			return;
		}
		
		if (_change)
		{
			if (EventDispatcher.getInstance().hasListener(EventType.ON_PLAYER_CHANGE_TO_AWAKENED_CLASS, player))
			{
				EventDispatcher.getInstance().notifyEventAsync(new OnPlayerChangeToAwakenedClass(player), player);
			}
		}
		else
		{
			player.sendPacket(ActionFailed.STATIC_PACKET);
		}
	}
}
