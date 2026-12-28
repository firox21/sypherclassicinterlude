package handlers.playeractions;

import org.syphercore.gameserver.handler.IPlayerActionHandler;
import org.syphercore.gameserver.model.ActionDataHolder;
import org.syphercore.gameserver.model.actor.Player;

/**
 * @date April 21, 2026
 */
public class CombatModeAction implements IPlayerActionHandler {
	public @Override void useAction(Player player, ActionDataHolder data, boolean ctrlPressed, boolean shiftPressed) {
		player.setCombatModeActive(!player.isCombatModeActive());
		player.sendMessage("Combat mode " + (player.isCombatModeActive() ? "activated." : "deactivated."));
	}
}