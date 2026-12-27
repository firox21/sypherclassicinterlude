package handlers.communityboard;

import org.emrgcore.gameserver.cache.HtmCache;
import org.emrgcore.gameserver.handler.CommunityBoardHandler;
import org.emrgcore.gameserver.handler.IWriteBoardHandler;
import org.emrgcore.gameserver.model.actor.Player;

/**
 * Memo board.
 */
public class MemoBoard implements IWriteBoardHandler
{
	private static final String[] COMMANDS =
	{
		"_bbsmemo",
		"_bbstopics"
	};
	
	@Override
	public String[] getCommunityBoardCommands()
	{
		return COMMANDS;
	}
	
	@Override
	public boolean parseCommunityBoardCommand(String command, Player player)
	{
		CommunityBoardHandler.getInstance().addBypass(player, "Memo Command", command);
		
		final String html = HtmCache.getInstance().getHtm(player, "data/html/CommunityBoard/memo.html");
		CommunityBoardHandler.separateAndSend(html, player);
		return true;
	}
	
	@Override
	public boolean writeCommunityBoardCommand(Player player, String arg1, String arg2, String arg3, String arg4, String arg5)
	{
		// TODO: Implement.
		return false;
	}
}
