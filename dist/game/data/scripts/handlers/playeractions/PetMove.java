package handlers.playeractions;

import org.syphercore.gameserver.ai.CtrlIntention;
import org.syphercore.gameserver.handler.IPlayerActionHandler;
import org.syphercore.gameserver.model.ActionDataHolder;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.actor.instance.Pet;
import org.syphercore.gameserver.network.SystemMessageId;

/**
 * Pet move to target player action handler.
 */
public class PetMove implements IPlayerActionHandler
{
	@Override
	public void useAction(Player player, ActionDataHolder data, boolean ctrlPressed, boolean shiftPressed)
	{
		if ((player.getPet() == null) || !player.getPet().isPet())
		{
			player.sendPacket(SystemMessageId.YOU_DO_NOT_HAVE_A_PET);
			return;
		}
		
		final Pet pet = player.getPet();
		if (pet.isUncontrollable())
		{
			player.sendPacket(SystemMessageId.WHEN_YOUR_PET_S_HUNGER_GAUGE_IS_AT_0_YOU_CANNOT_USE_YOUR_PET);
		}
		else if (pet.isBetrayed())
		{
			player.sendPacket(SystemMessageId.YOUR_SERVITOR_IS_UNRESPONSIVE_AND_WILL_NOT_OBEY_ANY_ORDERS);
		}
		else if ((player.getTarget() != null) && (pet != player.getTarget()) && !pet.isMovementDisabled())
		{
			pet.setFollowStatus(false);
			pet.getAI().setIntention(CtrlIntention.AI_INTENTION_MOVE_TO, player.getTarget().getLocation());
		}
	}
}
