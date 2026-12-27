package org.emrgcore.gameserver.network.clientpackets;

import java.util.Arrays;

import org.emrgcore.gameserver.data.xml.ActionData;
import org.emrgcore.gameserver.enums.PrivateStoreType;
import org.emrgcore.gameserver.handler.IPlayerActionHandler;
import org.emrgcore.gameserver.handler.PlayerActionHandler;
import org.emrgcore.gameserver.model.ActionDataHolder;
import org.emrgcore.gameserver.model.actor.Player;
import org.emrgcore.gameserver.model.actor.transform.TransformTemplate;
import org.emrgcore.gameserver.model.effects.AbstractEffect;
import org.emrgcore.gameserver.model.skill.AbnormalType;
import org.emrgcore.gameserver.model.skill.BuffInfo;
import org.emrgcore.gameserver.network.PacketLogger;
import org.emrgcore.gameserver.network.SystemMessageId;
import org.emrgcore.gameserver.network.serverpackets.ActionFailed;
import org.emrgcore.gameserver.network.serverpackets.RecipeShopManageList;

/**
 * This class manages the action use request.
 * 
 */
public class RequestActionUse extends ClientPacket {
	private int _actionId;
	private boolean _ctrlPressed;
	private boolean _shiftPressed;

	protected @Override void readImpl() {
		_actionId = readInt();
		_ctrlPressed = readInt() == 1;
		_shiftPressed = readByte() == 1;
	}

	protected @Override void runImpl() {
		final Player player = getPlayer();
		if (player == null)
			return;

		// Don't do anything if player is dead or confused
		if (player.isFakeDeath() && _actionId != 0 || player.isDead() || player.isControlBlocked()) {
			player.sendPacket(ActionFailed.STATIC_PACKET);
			return;
		}

		final BuffInfo info = player.getEffectList().getFirstBuffInfoByAbnormalType(AbnormalType.BOT_PENALTY);
		if (info != null) {
			for (final AbstractEffect effect : info.getEffects()) {
				if (!effect.checkCondition(_actionId)) {
					player.sendPacket(SystemMessageId.YOU_HAVE_BEEN_REPORTED_AS_AN_ILLEGAL_PROGRAM_USER_SO_YOUR_ACTIONS_HAVE_BEEN_RESTRICTED);
					player.sendPacket(ActionFailed.STATIC_PACKET);
					return;
				}
			}
		}

		if (player.isTransformed() && !player.getTransformation().get().isRiding()) {
			final TransformTemplate transformTemplate = player.getTransformation().get().getTemplate(player);
			final int[] allowedActions = transformTemplate.getBasicActionList();
			if (allowedActions == null || Arrays.binarySearch(allowedActions, _actionId) < 0) {
				player.sendPacket(ActionFailed.STATIC_PACKET);
				PacketLogger.warning(player + " used action which he does not have! Id = " + _actionId + " transform: " + player.getTransformation().get().getId());
				return;
			}
		}

		final ActionDataHolder actionHolder = ActionData.getInstance().getActionData(_actionId);
		if (actionHolder != null) {
			final IPlayerActionHandler actionHandler = PlayerActionHandler.getInstance().getHandler(actionHolder.getHandler());
			if (actionHandler != null) {
				actionHandler.useAction(player, actionHolder, player.isCombatModeActive() || _ctrlPressed, _shiftPressed);
				return;
			}
			PacketLogger.warning("Couldn't find handler with name: " + actionHolder.getHandler());
			return;
		}

		switch (_actionId) {
			case 51 -> { // General Manufacture
				// Player shouldn't be able to set stores if he/she is alike dead (dead or fake death)
				if (player.isAlikeDead() || player.isSellingBuffs()) {
					player.sendPacket(ActionFailed.STATIC_PACKET);
					return;
				}
				if (player.isInStoreMode()) {
					player.setPrivateStoreType(PrivateStoreType.NONE);
					player.broadcastUserInfo();
				}
				if (player.isSitting()) {
					player.standUp();
				}
				player.sendPacket(new RecipeShopManageList(player, false));
			}
			default -> PacketLogger.warning(player.getName() + ": unhandled action type " + _actionId);
		}
	}
}