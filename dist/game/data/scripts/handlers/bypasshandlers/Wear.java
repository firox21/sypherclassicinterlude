package handlers.bypasshandlers;

import java.util.StringTokenizer;
import java.util.logging.Level;

import org.syphercore.Config;
import org.syphercore.gameserver.data.xml.BuyListData;
import org.syphercore.gameserver.handler.IBypassHandler;
import org.syphercore.gameserver.model.actor.Creature;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.buylist.ProductList;
import org.syphercore.gameserver.network.serverpackets.ActionFailed;
import org.syphercore.gameserver.network.serverpackets.ShopPreviewList;

public class Wear implements IBypassHandler {
	private static final String[] COMMANDS = {
		"Wear"
	};

	public @Override final boolean useBypass(final String command, final Player player, final Creature target) {
		if (!target.isNpc() || !Config.ALLOW_WEAR)
			return false;
		try {
			final StringTokenizer st = new StringTokenizer(command, " ");
			st.nextToken();
			if (st.countTokens() < 1)
				return false;
			showWearWindow(player, Integer.parseInt(st.nextToken()));
			return true;
		} catch (final Exception e) {
			LOGGER.log(Level.WARNING, "Exception in " + getClass().getSimpleName(), e);
		}
		return false;
	}

	private void showWearWindow(final Player player, final int value) {
		final ProductList buyList = BuyListData.getInstance().getBuyList(value);
		if (buyList == null) {
			LOGGER.warning("BuyList not found! BuyListId:" + value);
			player.sendPacket(ActionFailed.STATIC_PACKET);
			return;
		}
		player.setInventoryBlockingStatus(true);
		player.sendPacket(new ShopPreviewList(buyList, player.getAdena(), player.getExpertiseLevel()));
	}

	public @Override final String[] getBypassList() {
		return COMMANDS;
	}
}