package handlers.playeractions;

import org.syphercore.gameserver.handler.IPlayerActionHandler;
import org.syphercore.gameserver.model.ActionDataHolder;
import org.syphercore.gameserver.model.actor.Player;

/**
 * Mount/Dismount player action handler.
 */
public class Ride implements IPlayerActionHandler
{
	@Override
	public void useAction(Player player, ActionDataHolder data, boolean ctrlPressed, boolean shiftPressed)
	{
		if (player.isTransformed() && player.getTransformation().get().isRiding())
		{
			player.stopTransformation(true);
			return;
		}
		player.mountPlayer(player.getPet());
	}
}
