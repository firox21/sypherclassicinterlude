package handlers.communityboard;

import org.syphercore.gameserver.cache.HtmCache;
import org.syphercore.gameserver.handler.CommunityBoardHandler;
import org.syphercore.gameserver.handler.IParseBoardHandler;
import org.syphercore.gameserver.model.actor.Player;

/**
 * Homepage board.
 * 
 */
public class HomepageBoard implements IParseBoardHandler {
	private static final String[] COMMANDS = {
		"_bbslink"
	};

	public @Override final String[] getCommunityBoardCommands() {
		return COMMANDS;
	}

	public @Override final boolean parseCommunityBoardCommand(final String command, final Player player) {
		CommunityBoardHandler.separateAndSend(HtmCache.getInstance().getHtm(player, "data/html/CommunityBoard/Custom/voucher.html"), player);
		return true;
	}
}