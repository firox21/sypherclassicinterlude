package handlers.actionshifthandlers;

import org.emrgcore.gameserver.enums.InstanceType;
import org.emrgcore.gameserver.handler.AdminCommandHandler;
import org.emrgcore.gameserver.handler.IActionShiftHandler;
import org.emrgcore.gameserver.model.WorldObject;
import org.emrgcore.gameserver.model.actor.Player;

public class PlayerActionShift implements IActionShiftHandler
{
	@Override
	public boolean action(Player player, WorldObject target, boolean interact)
	{
		if (player.isGM())
		{
			// Check if the GM already target this l2pcinstance
			if (player.getTarget() != target)
			{
				// Set the target of the Player player
				player.setTarget(target);
			}
			
			AdminCommandHandler.getInstance().useAdminCommand(player, "admin_character_info " + target.getName(), true);
		}
		return true;
	}
	
	@Override
	public InstanceType getInstanceType()
	{
		return InstanceType.Player;
	}
}
