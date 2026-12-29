package handlers.playeractions;

import org.syphercore.gameserver.handler.IPlayerActionHandler;
import org.syphercore.gameserver.model.ActionDataHolder;
import org.syphercore.gameserver.model.actor.Player;

import handlers.voicedcommandhandlers.NextTarget;

/**
 * Next Target (Range) button.
 */
public class TargetNextRange implements IPlayerActionHandler
{
	@Override
	public void useAction(Player player, ActionDataHolder data, boolean ctrlPressed, boolean shiftPressed)
	{
		NextTarget.selectTarget(player);
	}
}
