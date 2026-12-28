package org.syphercore.gameserver.handler;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Logger;

import org.syphercore.Config;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.network.SystemMessageId;
import org.syphercore.gameserver.util.Util;

/**
 * Community Board handler.
 * 
 */
public class CommunityBoardHandler implements IHandler<IParseBoardHandler, String> {
	private static final Logger LOG = Logger.getLogger(CommunityBoardHandler.class.getName());

	private final Map<String, IParseBoardHandler> _datatable = new HashMap<>();
	private final Map<Integer, String> _bypasses = new ConcurrentHashMap<>();

	public @Override void registerHandler(final IParseBoardHandler handler) {
		for (final String cmd : handler.getCommunityBoardCommands()) {
			if (cmd != null) {
				_datatable.put(cmd.toLowerCase(Locale.ENGLISH), handler);
			}
		}
	}

	public @Override synchronized void removeHandler(final IParseBoardHandler handler) {
		for (final String cmd : handler.getCommunityBoardCommands()) {
			_datatable.remove(cmd.toLowerCase());
		}
	}

	public @Override final IParseBoardHandler getHandler(final String cmd) {
		final String normalized = normalizeCommunityBoardBypass(cmd);
		if (normalized.isEmpty()) {
			return null;
		}
		final String lower = normalized.toLowerCase(Locale.ENGLISH);
		final IParseBoardHandler exact = _datatable.get(lower);
		if (exact != null) {
			return exact;
		}
		IParseBoardHandler best = null;
		int bestLen = -1;
		for (final IParseBoardHandler cb : _datatable.values()) {
			for (final String command : cb.getCommunityBoardCommands()) {
				if (command == null) {
					continue;
				}
				final String c = command.toLowerCase(Locale.ENGLISH);
				if (lower.startsWith(c) && (c.length() > bestLen)) {
					bestLen = c.length();
					best = cb;
				}
			}
		}
		return best;
	}

	public @Override final int size() {
		return _datatable.size();
	}

	public final boolean isCommunityBoardCommand(final String cmd) {
		return getHandler(cmd) != null;
	}

	public void handleParseCommand(final String command, final Player player) {
		if (player == null)
			return;
		if (!Config.ENABLE_COMMUNITY_BOARD) {
			player.sendPacket(SystemMessageId.THE_COMMUNITY_SERVER_IS_CURRENTLY_OFFLINE);
			return;
		}
		final String normalized = normalizeCommunityBoardBypass(command);
		final IParseBoardHandler cb = getHandler(normalized);
		if (cb == null) {
			LOG.warning(CommunityBoardHandler.class.getSimpleName() + ": Couldn't find parse handler for command " + command + "!");
			separateAndSend("<html><body><br><br><center>Community Board is not available.</center><br><br></body></html>", player);
			return;
		}
		cb.parseCommunityBoardCommand(normalized, player);
	}

	public void handleWriteCommand(final Player player, final String url, final String arg1, final String arg2, final String arg3, final String arg4, final String arg5) {
		if (player == null)
			return;
		if (!Config.ENABLE_COMMUNITY_BOARD) {
			player.sendPacket(SystemMessageId.THE_COMMUNITY_SERVER_IS_CURRENTLY_OFFLINE);
			return;
		}
		final String cmd = switch (url) {
			case "Topic" -> "_bbstop";
			case "Post" -> "_bbspos"; // TODO: Implement.
			case "Region" -> "_bbsloc";
			case "Notice" -> "_bbsclan";
			default -> {
				separateAndSend("<html><body><br><br><center>The command: " + url + " is not implemented yet.</center><br><br></body></html>", player);
				yield "";
			}
		};
		final IParseBoardHandler cb = getHandler(cmd);
		if (cb == null) {
			LOG.warning(CommunityBoardHandler.class.getSimpleName() + ": Couldn't find write handler for command " + cmd + "!");
			return;
		}
		if (!(cb instanceof IWriteBoardHandler)) {
			LOG.warning(CommunityBoardHandler.class.getSimpleName() + ": " + cb.getClass().getSimpleName() + " doesn't implement write!");
			return;
		}
		((IWriteBoardHandler) cb).writeCommunityBoardCommand(player, arg1, arg2, arg3, arg4, arg5);
	}

	public void addBypass(final Player player, final String title, final String bypass) {
		_bypasses.put(player.getObjectId(), title + "&" + bypass);
	}

	public final String removeBypass(final Player player) {
		return _bypasses.remove(player.getObjectId());
	}

	public static void separateAndSend(final String html, final Player player) {
		Util.sendCBHtml(player, html);
	}

	public static CommunityBoardHandler getInstance() {
		return SingletonHolder.INSTANCE;
	}

	private static final String normalizeCommunityBoardBypass(final String command) {
		if (command == null)
			return "";
		String s = command.trim();
		while (true) {
			final String lower = s.toLowerCase(Locale.ENGLISH);
			if (lower.startsWith("bypass "))
				s = s.substring(7).trim();
			else if (lower.startsWith("-h "))
				s = s.substring(3).trim();
			else
				break;
		}
		return s;
	}

	private static class SingletonHolder {
		protected static final CommunityBoardHandler INSTANCE = new CommunityBoardHandler();
	}
}