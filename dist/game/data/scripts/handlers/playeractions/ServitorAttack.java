package handlers.playeractions;

import org.syphercore.gameserver.ai.CtrlIntention;
import org.syphercore.gameserver.geoengine.GeoEngine;
import org.syphercore.gameserver.handler.IPlayerActionHandler;
import org.syphercore.gameserver.model.ActionDataHolder;
import org.syphercore.gameserver.model.WorldObject;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.actor.Summon;
import org.syphercore.gameserver.network.SystemMessageId;

/**
 * Servitor Attack player action handler.
 */
public class ServitorAttack implements IPlayerActionHandler
{
	@Override
	public void useAction(Player player, ActionDataHolder data, boolean ctrlPressed, boolean shiftPressed)
	{
		if (!player.hasServitors())
		{
			player.sendPacket(SystemMessageId.YOU_DO_NOT_HAVE_A_SERVITOR);
			return;
		}
		
		final WorldObject target = player.getTarget();
		if (target == null)
		{
			return;
		}
		
		final boolean targetOutOfRange = (player.calculateDistance3D(target) > 3000) || !GeoEngine.getInstance().canMoveToTarget(player, target);
		for (Summon summon : player.getServitors().values())
		{
			if (targetOutOfRange)
			{
				summon.getAI().setIntention(CtrlIntention.AI_INTENTION_FOLLOW, player);
			}
			else if (summon.canAttack(target, ctrlPressed))
			{
				summon.doAttack(target);
			}
		}
	}
}