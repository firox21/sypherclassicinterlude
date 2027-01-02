package handlers.itemhandlers;

import org.syphercore.gameserver.data.xml.VariationData;
import org.syphercore.gameserver.enums.PlayerAction;
import org.syphercore.gameserver.handler.IItemHandler;
import org.syphercore.gameserver.model.actor.Playable;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.events.EventType;
import org.syphercore.gameserver.model.events.ListenerRegisterType;
import org.syphercore.gameserver.model.events.annotations.RegisterEvent;
import org.syphercore.gameserver.model.events.annotations.RegisterType;
import org.syphercore.gameserver.model.events.impl.creature.player.OnPlayerDlgAnswer;
import org.syphercore.gameserver.model.item.instance.Item;
import org.syphercore.gameserver.model.options.VariationFee;
import org.syphercore.gameserver.network.clientpackets.AbstractRefinePacket;
import org.syphercore.gameserver.network.serverpackets.ActionFailed;
import org.syphercore.gameserver.network.serverpackets.ConfirmDlg;

import ai.AbstractNpcAI;

/**
 * @date April 20, 2026
 */
public class AutoAugmentStone extends AbstractNpcAI implements IItemHandler {
	private static final String QUICK_VAR_WAPON = "@autoAugmentWeapon";
	private static final String QUICK_VAR_STONE= "@autoAugmentStone";

	public @Override final boolean useItem(final Playable playable, final Item item, final boolean forceUse) {
		if (!(playable instanceof final Player player))
			return false;
		final Item wapon = player.getActiveWeaponInstance();
		if (wapon == null) {
			player.sendMessage("You must equip a weapon to use the Auto Augmentation Stone.");
			player.sendPacket(ActionFailed.STATIC_PACKET);
			return false;
		}
		player.getQuickVariables().set(QUICK_VAR_WAPON, wapon);
		player.getQuickVariables().set(QUICK_VAR_STONE, item);
		if (wapon.isAugmented()) {
			final ConfirmDlg dlg = new ConfirmDlg("Are you sure you want to remove the existing augmentation from your weapon? This will consume the Life Stone, the Adena required to remove it and the required gems.");
			dlg.addTime(10_000);
			player.sendPacket(dlg);
			player.addAction(PlayerAction.AUTO_AUGMENT);
			player.sendPacket(ActionFailed.STATIC_PACKET);
			return false;
		}
		handleAugmentCheck(player);
		return true;
	}

	@RegisterEvent(EventType.ON_PLAYER_DLG_ANSWER)
	@RegisterType(ListenerRegisterType.GLOBAL_PLAYERS)
	public void onPlayerDlgAnswer(final OnPlayerDlgAnswer event) {
		final Player player = event.getPlayer();
		if (!player.removeAction(PlayerAction.AUTO_AUGMENT))
			return;
		if (event.getAnswer() == 1) {
			final Object waponObject = player.getQuickVariables().getObject(QUICK_VAR_WAPON);
			if (!(waponObject instanceof final Item wapon))
				return;
			// Checked before removing, so a refused augment cannot cost the old one.
			if (!AbstractRefinePacket.isValid(player)) {
				return;
			}
			if (!AbstractRefinePacket.removeAugment(player, wapon.getObjectId(), false)) {
				player.sendMessage("Failed to remove existing augmentation. Please try again.");
				return;
			}
			handleAugmentCheck(player);
		}
	}

	private void handleAugmentCheck(final Player player) {
		final Object stoneObject = player.getQuickVariables().getObject(QUICK_VAR_STONE);
		if (!(stoneObject instanceof final Item stone))
			return;
		final Object waponObject = player.getQuickVariables().getObject(QUICK_VAR_WAPON);
		if (!(waponObject instanceof final Item wapon))
			return;
		final VariationFee fee = VariationData.getInstance().getFee(wapon.getId(), stone.getId());
		if (fee == null) {
			player.sendMessage("This item cannot be used for auto augmentation.");
			return;
		}
		final Item feeGems = player.getInventory().getItemByItemId(fee.getItemId());
		if (feeGems == null) {
			player.sendMessage("You do not have the required gems to use the Auto Augmentation Stone.");
			return;
		}
		if (!AbstractRefinePacket.doAugment(player, wapon.getObjectId(), stone.getObjectId(), feeGems.getObjectId(), fee.getItemCount(), false)) {
			player.sendMessage("Augmentation failed. Please try again.");
			return;
		}
	}
}