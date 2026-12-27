package handlers.playeractions;

import org.emrgcore.gameserver.handler.IPlayerActionHandler;
import org.emrgcore.gameserver.model.ActionDataHolder;
import org.emrgcore.gameserver.model.actor.Player;
import org.emrgcore.gameserver.network.serverpackets.ActionFailed;

/**
 * Tactical Signs setting player action handler.
 */
public class TacticalSignUse implements IPlayerActionHandler
{
	@Override
	public void useAction(Player player, ActionDataHolder data, boolean ctrlPressed, boolean shiftPressed)
	{
		if ((!player.isInParty() || (player.getTarget() == null) || !player.getTarget().isCreature()))
		{
			player.sendPacket(ActionFailed.STATIC_PACKET);
			return;
		}
		
		player.getParty().addTacticalSign(player, data.getOptionId(), player.getTarget().asCreature());
	}
}
