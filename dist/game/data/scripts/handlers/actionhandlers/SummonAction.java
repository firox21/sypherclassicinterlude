package handlers.actionhandlers;

import org.syphercore.gameserver.ai.CtrlIntention;
import org.syphercore.gameserver.enums.InstanceType;
import org.syphercore.gameserver.handler.IActionHandler;
import org.syphercore.gameserver.model.WorldObject;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.events.EventDispatcher;
import org.syphercore.gameserver.model.events.EventType;
import org.syphercore.gameserver.model.events.impl.creature.player.OnPlayerSummonTalk;
import org.syphercore.gameserver.network.SystemMessageId;
import org.syphercore.gameserver.network.serverpackets.ActionFailed;
import org.syphercore.gameserver.network.serverpackets.PetStatusShow;

public class SummonAction implements IActionHandler
{
	@Override
	public boolean action(Player player, WorldObject target, boolean interact)
	{
		// Aggression target lock effect
		if (player.isLockedTarget() && (player.getLockedTarget() != target))
		{
			player.sendPacket(SystemMessageId.FAILED_TO_CHANGE_ENMITY);
			return false;
		}
		
		if ((player == target.asSummon().getOwner()) && (player.getTarget() == target))
		{
			player.sendPacket(new PetStatusShow(target.asSummon()));
			player.updateNotMoveUntil();
			player.sendPacket(ActionFailed.STATIC_PACKET);
			
			// Notify to scripts
			if (EventDispatcher.getInstance().hasListener(EventType.ON_PLAYER_SUMMON_TALK, target))
			{
				EventDispatcher.getInstance().notifyEventAsync(new OnPlayerSummonTalk(target.asSummon()), target);
			}
		}
		else if (player.getTarget() != target)
		{
			player.setTarget(target);
		}
		else if (interact)
		{
			if (target.isAutoAttackable(player))
			{
				player.getAI().setIntention(CtrlIntention.AI_INTENTION_ATTACK, target);
				player.onActionRequest();
			}
			else
			{
				// This Action Failed packet avoids player getting stuck when clicking three or more times
				player.sendPacket(ActionFailed.STATIC_PACKET);
				if (target.asSummon().isInsideRadius2D(player, 150))
				{
					player.updateNotMoveUntil();
				}
				// else if (GeoEngine.getInstance().canMoveToTarget(player, target))
				// {
				player.getAI().setIntention(CtrlIntention.AI_INTENTION_FOLLOW, target);
				// }
			}
		}
		return true;
	}
	
	@Override
	public InstanceType getInstanceType()
	{
		return InstanceType.Summon;
	}
}
