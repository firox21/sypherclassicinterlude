package handlers.playeractions;

import org.emrgcore.gameserver.ai.CtrlIntention;
import org.emrgcore.gameserver.geoengine.GeoEngine;
import org.emrgcore.gameserver.handler.IPlayerActionHandler;
import org.emrgcore.gameserver.model.ActionDataHolder;
import org.emrgcore.gameserver.model.WorldObject;
import org.emrgcore.gameserver.model.actor.Player;
import org.emrgcore.gameserver.model.actor.instance.Pet;
import org.emrgcore.gameserver.network.SystemMessageId;

/**
 * Pet attack player action handler.
 */
public class PetAttack implements IPlayerActionHandler
{
	@Override
	public void useAction(Player player, ActionDataHolder data, boolean ctrlPressed, boolean shiftPressed)
	{
		final Pet pet = player.getPet();
		if ((pet == null) || !pet.isPet())
		{
			player.sendPacket(SystemMessageId.YOU_DO_NOT_HAVE_A_PET);
			return;
		}
		
		if (pet.isUncontrollable())
		{
			player.sendPacket(SystemMessageId.WHEN_YOUR_PET_S_HUNGER_GAUGE_IS_AT_0_YOU_CANNOT_USE_YOUR_PET);
			return;
		}
		
		if (pet.isBetrayed())
		{
			player.sendPacket(SystemMessageId.YOUR_SERVITOR_IS_UNRESPONSIVE_AND_WILL_NOT_OBEY_ANY_ORDERS);
			return;
		}
		
		final WorldObject target = player.getTarget();
		if (target == null)
		{
			return;
		}
		
		if ((player.calculateDistance3D(target) > 3000) || !GeoEngine.getInstance().canMoveToTarget(pet, target))
		{
			pet.getAI().setIntention(CtrlIntention.AI_INTENTION_FOLLOW, player);
		}
		else if (pet.canAttack(target, ctrlPressed))
		{
			pet.doAttack(target);
		}
	}
}
