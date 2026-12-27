package handlers.communityboard;

import org.emrgcore.gameserver.cache.HtmCache;
import org.emrgcore.gameserver.handler.CommunityBoardHandler;
import org.emrgcore.gameserver.handler.IParseBoardHandler;
import org.emrgcore.gameserver.model.actor.Player;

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