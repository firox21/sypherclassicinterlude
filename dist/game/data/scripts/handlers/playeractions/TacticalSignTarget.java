package handlers.playeractions;

import org.emrgcore.gameserver.handler.IPlayerActionHandler;
import org.emrgcore.gameserver.model.ActionDataHolder;
import org.emrgcore.gameserver.model.actor.Player;
import org.emrgcore.gameserver.network.serverpackets.ActionFailed;

/**
 * Tactical Signs targeting player action handler.
 */
public class TacticalSignTarget implements IPlayerActionHandler
{
	@Override
	public void useAction(Player player, ActionDataHolder data, boolean ctrlPressed, boolean shiftPressed)
	{
		if (!player.isInParty())
		{
			player.sendPacket(ActionFailed.STATIC_PACKET);
			return;
		}
		
		player.getParty().setTargetBasedOnTacticalSignId(player, data.getOptionId());
	}
}
