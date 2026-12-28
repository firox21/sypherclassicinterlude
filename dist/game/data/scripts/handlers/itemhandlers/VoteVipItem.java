package handlers.itemhandlers;

import java.text.SimpleDateFormat;
import java.util.concurrent.TimeUnit;

import org.syphercore.Config;
import org.syphercore.gameserver.handler.IItemHandler;
import org.syphercore.gameserver.model.StatSet;
import org.syphercore.gameserver.model.actor.Playable;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.item.instance.Item;
import org.syphercore.gameserver.model.variables.PlayerVariables;
import org.syphercore.gameserver.model.vip.VipManager;
import org.syphercore.gameserver.network.serverpackets.ActionFailed;
import org.syphercore.gameserver.network.serverpackets.SocialAction;
import org.syphercore.gameserver.network.serverpackets.vip.ReceiveVipInfo;

public class VoteVipItem implements IItemHandler {
	public @Override final boolean useItem(final Playable playable, final Item item, final boolean forceUse) {
		final Player player = playable.asPlayer();
		if (player == null)
			return false;
		if (!Config.VIP_SYSTEM_ENABLED) {
			player.sendPacket(ActionFailed.STATIC_PACKET);
			return false;
		}
		if ((item == null) || (item.getCount() < 1)) {
			return false;
		}
		try {
			final StatSet set = item.getTemplate().getStatSet();
			final int vipTime = set.getInt("vipTime", 0);
			if (vipTime <= 0) {
				player.sendPacket(ActionFailed.STATIC_PACKET);
				return false;
			}
			final TimeUnit timeUnit = set.getEnum("vipTimeUnit", TimeUnit.class, TimeUnit.HOURS);
			if (timeUnit == null) {
				player.sendPacket(ActionFailed.STATIC_PACKET);
				return false;
			}
			if (!player.destroyItem("VoteVipItem", item, 1, player, false)) {
				return false;
			}
			final long now = System.currentTimeMillis();
			final long addTime = timeUnit.toMillis(vipTime);
			final long currentPoints = player.getVipPoints();
			if (currentPoints < 1) {
				player.getVariables().set(PlayerVariables.VIP_POINTS, 1L);
			}
			final long oldExpiration = Math.max(now, player.getVipTierExpiration());
			final long newExpiration = oldExpiration + addTime;
			player.setVipTierExpiration(newExpiration);
			player.setVipTier(VipManager.getInstance().getVipTier(player.getVipPoints()));
			VipManager.getInstance().manageTier(player);
			player.getVariables().storeMe();
			player.sendPacket(new ReceiveVipInfo(player));
			player.sendMessage("Your VIP status is active until " + new SimpleDateFormat("dd.MM.yyyy HH:mm").format(newExpiration) + ".");
			player.broadcastPacket(new SocialAction(player.getObjectId(), SocialAction.GIVE_HERO));
			return true;
		} catch (final Exception e) {
			player.sendPacket(ActionFailed.STATIC_PACKET);
			return false;
		}
	}
}