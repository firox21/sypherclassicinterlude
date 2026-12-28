package handlers.actionshifthandlers;

import org.syphercore.gameserver.enums.InstanceType;
import org.syphercore.gameserver.handler.AdminCommandHandler;
import org.syphercore.gameserver.handler.IActionShiftHandler;
import org.syphercore.gameserver.model.WorldObject;
import org.syphercore.gameserver.model.actor.Player;

public class SummonActionShift implements IActionShiftHandler
{
	@Override
	public boolean action(Player player, WorldObject target, boolean interact)
	{
		if (player.isGM())
		{
			if (player.getTarget() != target)
			{
				// Set the target of the Player player
				player.setTarget(target);
			}
			
			AdminCommandHandler.getInstance().useAdminCommand(player, "admin_summon_info", true);
		}
		return true;
	}
	
	@Override
	public InstanceType getInstanceType()
	{
		return InstanceType.Summon;
	}
}