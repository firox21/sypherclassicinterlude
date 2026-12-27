package handlers.bypasshandlers;

import java.util.StringTokenizer;
import java.util.logging.Level;

import org.emrgcore.Config;
import org.emrgcore.gameserver.data.xml.BuyListData;
import org.emrgcore.gameserver.handler.IBypassHandler;
import org.emrgcore.gameserver.model.actor.Creature;
import org.emrgcore.gameserver.model.actor.Player;
import org.emrgcore.gameserver.model.buylist.ProductList;
import org.emrgcore.gameserver.network.serverpackets.ActionFailed;
import org.emrgcore.gameserver.network.serverpackets.ShopPreviewList;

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