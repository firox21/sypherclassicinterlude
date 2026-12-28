package handlers.voicedcommandhandlers;

import org.syphercore.Config;
import org.syphercore.gameserver.handler.IVoicedCommandHandler;
import org.syphercore.gameserver.model.World;
import org.syphercore.gameserver.model.actor.Player;

public class Online implements IVoicedCommandHandler
{
	private static final String[] VOICED_COMMANDS =
	{
		"online"
	};
	
	@Override
	public boolean useVoicedCommand(String command, Player player, String target)
	{
		if (command.equals("online") && Config.ENABLE_ONLINE_COMMAND)
		{
			final int count = World.getInstance().getPlayers().size();
			if (count > 1)
			{
				player.sendMessage("There are " + count + " players online!");
			}
			else
			{
				player.sendMessage("There is 1 player online!");
			}
		}
		return true;
	}
	
	@Override
	public String[] getVoicedCommandList()
	{
		return VOICED_COMMANDS;
	}
}
