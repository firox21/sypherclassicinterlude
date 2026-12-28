package handlers.usercommandhandlers;

import org.syphercore.gameserver.handler.IUserCommandHandler;
import org.syphercore.gameserver.model.actor.Player;

/**
 * @date April 21, 2026
 */
public class CombatMode implements IUserCommandHandler {
	private static final int[] COMMAND_IDS = {
		167
	};

	public @Override final boolean useUserCommand(final int id, final Player player) {
		if (COMMAND_IDS[0] != id)
			return false;
		player.setCombatModeActive(!player.isCombatModeActive());
		player.sendMessage("Combat mode " + (player.isCombatModeActive() ? "activated." : "deactivated."));
		return true;
	}

	public @Override final int[] getUserCommandList() {
		return COMMAND_IDS;
	}
}