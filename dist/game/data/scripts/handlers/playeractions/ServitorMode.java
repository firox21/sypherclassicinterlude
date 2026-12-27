package handlers.playeractions;

import org.emrgcore.gameserver.ai.SummonAI;
import org.emrgcore.gameserver.handler.IPlayerActionHandler;
import org.emrgcore.gameserver.model.ActionDataHolder;
import org.emrgcore.gameserver.model.actor.Player;
import org.emrgcore.gameserver.network.SystemMessageId;

/**
 * Servitor passive/defend mode player action handler.
 */
public class ServitorMode implements IPlayerActionHandler
{
	@Override
	public void useAction(Player player, ActionDataHolder data, boolean ctrlPressed, boolean shiftPressed)
	{
		if (!player.hasServitors())
		{
			player.sendPacket(SystemMessageId.YOU_DO_NOT_HAVE_A_SERVITOR);
			return;
		}
		
		switch (data.getOptionId())
		{
			case 1: // Passive mode
			{
				player.getServitors().values().forEach(s ->
				{
					if (s.isBetrayed())
					{
						player.sendPacket(SystemMessageId.YOUR_SERVITOR_IS_UNRESPONSIVE_AND_WILL_NOT_OBEY_ANY_ORDERS);
						return;
					}
					
					((SummonAI) s.getAI()).setDefending(false);
				});
				break;
			}
			case 2: // Defending mode
			{
				player.getServitors().values().forEach(s ->
				{
					if (s.isBetrayed())
					{
						player.sendPacket(SystemMessageId.YOUR_SERVITOR_IS_UNRESPONSIVE_AND_WILL_NOT_OBEY_ANY_ORDERS);
						return;
					}
					
					((SummonAI) s.getAI()).setDefending(true);
				});
			}
		}
	}
}
