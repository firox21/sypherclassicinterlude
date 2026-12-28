package handlers.playeractions;

import org.syphercore.gameserver.handler.IPlayerActionHandler;
import org.syphercore.gameserver.model.ActionDataHolder;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.network.serverpackets.ExInzoneWaiting;

/**
 * Instance Zone Info player action handler.
 */
public class InstanceZoneInfo implements IPlayerActionHandler
{
	@Override
	public void useAction(Player player, ActionDataHolder data, boolean ctrlPressed, boolean shiftPressed)
	{
		player.sendPacket(new ExInzoneWaiting(player, false));
	}
}
