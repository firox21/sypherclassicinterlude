package handlers.playeractions;

import org.syphercore.gameserver.handler.IPlayerActionHandler;
import org.syphercore.gameserver.model.ActionDataHolder;
import org.syphercore.gameserver.model.actor.Player;

/**
 * Run/Walk player action handler.
 */
public class RunWalk implements IPlayerActionHandler
{
	@Override
	public void useAction(Player player, ActionDataHolder data, boolean ctrlPressed, boolean shiftPressed)
	{
		if (player.isRunning())
		{
			player.setWalking();
		}
		else
		{
			player.setRunning();
		}
	}
}
