package handlers.playeractions;

import org.syphercore.gameserver.handler.IPlayerActionHandler;
import org.syphercore.gameserver.instancemanager.AirShipManager;
import org.syphercore.gameserver.model.ActionDataHolder;
import org.syphercore.gameserver.model.actor.Player;

/**
 * Airship Action player action handler.
 */
public class AirshipAction implements IPlayerActionHandler
{
	@Override
	public void useAction(Player player, ActionDataHolder data, boolean ctrlPressed, boolean shiftPressed)
	{
		if (!player.isInAirShip())
		{
			return;
		}
		
		switch (data.getOptionId())
		{
			case 1: // Steer
			{
				if (player.getAirShip().setCaptain(player))
				{
					player.broadcastUserInfo();
				}
				break;
			}
			case 2: // Cancel Control
			{
				if (player.getAirShip().isCaptain(player) && player.getAirShip().setCaptain(null))
				{
					player.broadcastUserInfo();
				}
				break;
			}
			case 3: // Destination Map
			{
				AirShipManager.getInstance().sendAirShipTeleportList(player);
				break;
			}
			case 4: // Exit Airship
			{
				if (player.getAirShip().isCaptain(player))
				{
					if (player.getAirShip().setCaptain(null))
					{
						player.broadcastUserInfo();
					}
				}
				else if (player.getAirShip().isInDock())
				{
					player.getAirShip().oustPlayer(player);
				}
			}
		}
	}
}
