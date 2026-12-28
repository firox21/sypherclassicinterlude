package org.syphercore.gameserver.model.zone.type;

import org.syphercore.gameserver.model.actor.Creature;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.zone.ZoneId;
import org.syphercore.gameserver.model.zone.ZoneType;
import org.syphercore.gameserver.network.SystemMessageId;
import org.syphercore.gameserver.network.serverpackets.ExShowScreenMessage;

/**
 * Custom combat (PvP) area: while inside, name color is forced green (clears PvP flag for the typical green look).
 * Compass is reported as general zone so the client does not show the stock PVP nameplate line ("Combat Zone").
 * On exit, the normal PvP flag timer starts so the player remains flagged for a while.
 * <p>
 * Enter/leave chat lines use {@link SystemMessageId#YOU_HAVE_ENTERED_A_COMBAT_ZONE} / {@link SystemMessageId#YOU_HAVE_LEFT_A_COMBAT_ZONE}.
 * The decorated center HUD uses {@link ExShowScreenMessage} (fade + upper effect) on enter so it runs on every zone entry, not only on compass transitions.
 */
public class CustomPvpZone extends ZoneType {
	public static final int COMBAT_NAME_GREEN = 0x00FF00;

	public CustomPvpZone(final int id) {
		super(id);
	}

	protected @Override void onEnter(final Creature creature) {
		if (!(creature instanceof final Player player))
			return;
		setInsideParams(player, true);
		broadcastAll(player);
	}

	protected @Override void onExit(final Creature creature) {
		if (!(creature instanceof final Player player))
			return;
		setInsideParams(player, false);
		broadcastAll(player);
	}

	private static void setInsideParams(final Player player, final boolean inside) {
		player.setInsideZone(ZoneId.PVP, inside);
		player.setInsideZone(ZoneId.NO_STORE, inside);
		player.setInsideCustomPvpZone(inside);
		if (inside) {
			player.stopPvPFlag();
			player.sendPacket(SystemMessageId.YOU_HAVE_ENTERED_A_COMBAT_ZONE);
			player.sendPacket(new ExShowScreenMessage("You entered Combat Zone", ExShowScreenMessage.TOP_CENTER, 4000, 0, true, true));
			return;
		}
		player.updatePvPStatus();
		player.sendPacket(SystemMessageId.YOU_HAVE_LEFT_A_COMBAT_ZONE);
	}

	private static void broadcastAll(final Player player) {
		player.revalidateZone(true);
		player.broadcastUserInfo();
		player.broadcastCharInfo();
	}
}