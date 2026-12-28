package handlers.usercommandhandlers;

import org.syphercore.gameserver.handler.IUserCommandHandler;
import org.syphercore.gameserver.model.CommandChannel;
import org.syphercore.gameserver.model.Party;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.network.SystemMessageId;
import org.syphercore.gameserver.network.serverpackets.SystemMessage;

/**
 * Channel Delete user command.
 */
public class ChannelDelete implements IUserCommandHandler
{
	private static final int[] COMMAND_IDS =
	{
		93
	};
	
	@Override
	public boolean useUserCommand(int id, Player player)
	{
		if (id != COMMAND_IDS[0])
		{
			return false;
		}
		
		final Party party = player.getParty();
		if ((party != null) && party.isLeader(player) && party.isInCommandChannel() && party.getCommandChannel().getLeader().equals(player))
		{
			final CommandChannel channel = party.getCommandChannel();
			channel.broadcastPacket(new SystemMessage(SystemMessageId.THE_COMMAND_CHANNEL_HAS_BEEN_DISBANDED));
			channel.disbandChannel();
			return true;
		}
		
		return false;
	}
	
	@Override
	public int[] getUserCommandList()
	{
		return COMMAND_IDS;
	}
}
