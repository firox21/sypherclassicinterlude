package handlers.bypasshandlers;

import java.util.logging.Level;

import org.syphercore.gameserver.handler.IBypassHandler;
import org.syphercore.gameserver.instancemanager.DimensionalRiftManager;
import org.syphercore.gameserver.model.Party;
import org.syphercore.gameserver.model.actor.Creature;
import org.syphercore.gameserver.model.actor.Player;

public class Rift implements IBypassHandler
{
	private static final String[] COMMANDS =
	{
		"enterrift",
		"changeriftroom",
		"exitrift"
	};
	
	@Override
	public boolean useBypass(String command, Player player, Creature target)
	{
		if (!target.isNpc())
		{
			return false;
		}
		
		if (command.toLowerCase().startsWith(COMMANDS[0])) // EnterRift
		{
			try
			{
				final Byte b1 = Byte.parseByte(command.substring(10)); // Selected Area: Recruit, Soldier etc
				DimensionalRiftManager.getInstance().start(player, b1, target.asNpc());
				return true;
			}
			catch (Exception e)
			{
				LOGGER.log(Level.WARNING, "Exception in " + getClass().getSimpleName(), e);
			}
		}
		else
		{
			final Party party = player.getParty();
			final boolean inRift = player.isInParty() && party.isInDimensionalRift();
			if (command.toLowerCase().startsWith(COMMANDS[1])) // ChangeRiftRoom
			{
				if (inRift)
				{
					party.getDimensionalRift().manualTeleport(player, target.asNpc());
				}
				else
				{
					DimensionalRiftManager.getInstance().handleCheat(player, target.asNpc());
				}
				
				return true;
			}
			else if (command.toLowerCase().startsWith(COMMANDS[2])) // ExitRift
			{
				if (inRift)
				{
					party.getDimensionalRift().manualExitRift(player, target.asNpc());
				}
				else
				{
					DimensionalRiftManager.getInstance().handleCheat(player, target.asNpc());
				}
			}
			return true;
		}
		return false;
	}
	
	@Override
	public String[] getBypassList()
	{
		return COMMANDS;
	}
}
