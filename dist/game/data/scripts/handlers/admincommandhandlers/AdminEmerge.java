package handlers.admincommandhandlers;

import java.util.StringTokenizer;

import org.syphercore.gameserver.handler.IAdminCommandHandler;
import org.syphercore.gameserver.model.actor.Player;

import baylee.BayleeUtils;

/**
 * @author THEWIZARDLIZ
 * @date April 30, 2026
 */
public class AdminEmerge implements IAdminCommandHandler {
	private static final String[] ADMIN_COMMANDS = {
		"admin_build_dat"
	};

	public @Override final boolean useAdminCommand(final String command, final Player activeChar) {
		if (command.startsWith(ADMIN_COMMANDS[0])) {
			final StringTokenizer st = new StringTokenizer(command);
			st.nextToken();
			switch (st.nextToken()) {
				case "npcname" -> {
					try {
						final boolean colorAggro = Boolean.parseBoolean(st.nextToken());
						final boolean colorSocial = Boolean.parseBoolean(st.nextToken());
						BayleeUtils.updateNpcTitleColors(colorAggro, colorSocial);
					} catch (final Exception e) {
						activeChar.sendMessage("Usage: //build_dat npcname <colorAggro true/false> <colorSocial true/false>");
					}
				}
			}
			return true;
		}
		return false;
	}

	public @Override final String[] getAdminCommandList() {
		return ADMIN_COMMANDS;
	}
}