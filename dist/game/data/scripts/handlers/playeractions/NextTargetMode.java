package handlers.playeractions;

import org.syphercore.gameserver.handler.IPlayerActionHandler;
import org.syphercore.gameserver.model.ActionDataHolder;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.network.serverpackets.ExShowScreenMessage;

/**
 * The client switched Next Target between monsters and players (Ctrl+T); tell the player which it is now.
 */
public class NextTargetMode implements IPlayerActionHandler
{
	@Override
	public void useAction(Player player, ActionDataHolder data, boolean ctrlPressed, boolean shiftPressed)
	{
		final String text = "Change next target: '" + (data.getOptionId() == 1 ? "PC" : "Monster") + "'";
		player.sendPacket(new ExShowScreenMessage(text, ExShowScreenMessage.TOP_CENTER, 3000));
		player.sendMessage(text);
	}
}
