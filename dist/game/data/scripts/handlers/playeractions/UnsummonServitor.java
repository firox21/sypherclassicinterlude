package handlers.playeractions;

import org.syphercore.gameserver.handler.IPlayerActionHandler;
import org.syphercore.gameserver.model.ActionDataHolder;
import org.syphercore.gameserver.model.WorldObject;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.actor.Summon;
import org.syphercore.gameserver.network.SystemMessageId;

/**
 * Unsummon Servitor player action handler.
 */
public class UnsummonServitor implements IPlayerActionHandler
{
	@Override
	public void useAction(Player player, ActionDataHolder data, boolean ctrlPressed, boolean shiftPressed)
	{
		boolean canUnsummon = true;
		if (player.hasServitors())
		{
			for (Summon s : player.getServitors().values())
			{
				if (s.isBetrayed())
				{
					player.sendPacket(SystemMessageId.YOUR_SERVITOR_IS_UNRESPONSIVE_AND_WILL_NOT_OBEY_ANY_ORDERS);
					canUnsummon = false;
					break;
				}
				else if (s.isAttackingNow() || s.isInCombat() || s.isMovementDisabled())
				{
					player.sendPacket(SystemMessageId.A_SERVITOR_WHOM_IS_ENGAGED_IN_BATTLE_CANNOT_BE_DE_ACTIVATED);
					canUnsummon = false;
					break;
				}
			}
			
			if (canUnsummon)
			{
				final WorldObject target = player.getTarget();
				if ((target != null) && target.isSummon() && (target.asSummon().getOwner() == player) && !target.isPet())
				{
					target.asSummon().unSummon(player);
				}
				else
				{
					player.getServitors().values().forEach(s -> s.unSummon(player));
				}
			}
		}
		else
		{
			player.sendPacket(SystemMessageId.YOU_DO_NOT_HAVE_A_SERVITOR);
		}
	}
}
