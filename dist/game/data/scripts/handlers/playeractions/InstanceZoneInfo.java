package handlers.playeractions;

import org.emrgcore.gameserver.handler.IPlayerActionHandler;
import org.emrgcore.gameserver.model.ActionDataHolder;
import org.emrgcore.gameserver.model.actor.Player;
import org.emrgcore.gameserver.network.serverpackets.ExInzoneWaiting;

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
