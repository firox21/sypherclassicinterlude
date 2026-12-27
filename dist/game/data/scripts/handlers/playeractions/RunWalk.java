package handlers.playeractions;

import org.emrgcore.gameserver.handler.IPlayerActionHandler;
import org.emrgcore.gameserver.model.ActionDataHolder;
import org.emrgcore.gameserver.model.actor.Player;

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
