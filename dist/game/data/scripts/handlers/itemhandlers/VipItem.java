package handlers.itemhandlers;

import java.text.SimpleDateFormat;
import java.util.concurrent.TimeUnit;

import org.syphercore.gameserver.handler.IItemHandler;
import org.syphercore.gameserver.instancemanager.PremiumManager;
import org.syphercore.gameserver.model.StatSet;
import org.syphercore.gameserver.model.actor.Playable;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.item.instance.Item;
import org.syphercore.gameserver.network.serverpackets.ActionFailed;
import org.syphercore.gameserver.network.serverpackets.InventoryUpdate;
import org.syphercore.gameserver.network.serverpackets.SocialAction;

public class VipItem implements IItemHandler {
	public @Override final boolean useItem(final Playable playable, final Item item, final boolean forceUse) {
		final Player player = playable.asPlayer();
		if (player == null)
			return false;
		try {
			final StatSet set = item.getTemplate().getStatSet();
			final int premiumTime = set.getInt("premiumTime", 0);
			if (premiumTime <= 0) {
				player.sendPacket(ActionFailed.STATIC_PACKET);
				return false;
			}
			final TimeUnit timeUnit = set.getEnum("premiumTimeUnit", TimeUnit.class, TimeUnit.DAYS);
			if (timeUnit == null) {
				player.sendPacket(ActionFailed.STATIC_PACKET);
				return false;
			}
			final PremiumManager manager = PremiumManager.getInstance();
			final String accountName = player.getAccountName();
			manager.addPremiumTime(accountName, premiumTime, timeUnit);
			player.sendMessage(String.format("Your account will now have premium status until %s.", new SimpleDateFormat("dd.MM.yyyy HH:mm").format(manager.getPremiumExpiration(accountName))));
			player.broadcastPacket(new SocialAction(player.getObjectId(), SocialAction.GIVE_HERO));
			final Item removedItem = player.getInventory().destroyItem("Item", item, player, null);
			final InventoryUpdate iu = new InventoryUpdate();
			iu.addRemovedItem(removedItem);
			player.sendInventoryUpdate(iu);
			return true;
		} catch (final Exception e) {
			player.sendPacket(ActionFailed.STATIC_PACKET);
			e.printStackTrace();
			return false;
		}
	}
}