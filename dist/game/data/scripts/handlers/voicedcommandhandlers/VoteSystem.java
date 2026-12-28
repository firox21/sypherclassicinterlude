package handlers.voicedcommandhandlers;

import org.syphercore.Config;
import org.syphercore.gameserver.enums.VoteSite;
import org.syphercore.gameserver.handler.IVoicedCommandHandler;
import org.syphercore.gameserver.instancemanager.VoteManager;
import org.syphercore.gameserver.model.actor.Player;

public class VoteSystem implements IVoicedCommandHandler
{
	private static final String[] VOICED_COMMANDS =
	{
		Config.CUSTOM_VOTE_COMMAND_CMD
	};
	
	@Override
	public boolean useVoicedCommand(String command, Player player, String params)
	{
		if (command.equalsIgnoreCase(Config.CUSTOM_VOTE_COMMAND_CMD))
		{
			if (!Config.CUSTOM_VOTE_ENABLE)
			{
				player.sendMessage("The rewards system has been disabled by your administrator");
				return false;
			}
			if (!Config.CUSTOM_VOTE_COMMAND_ENABLE)
			{
				player.sendMessage("Voting command reward is disabled");
				return false;
			}
			if (player.isJailed())
			{
				player.sendMessage("You can't use that function while incarcerated");
				return false;
			}

			new Thread(() ->
			{
				VoteManager.getInatance().getReward(player, VoteSite.HOPZONE.ordinal());
			}).start();
			
		}
		return true;
	}
	
	@Override
	public String[] getVoicedCommandList()
	{
		return VOICED_COMMANDS;
	}
}