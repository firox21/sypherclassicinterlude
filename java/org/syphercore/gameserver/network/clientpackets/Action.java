package org.syphercore.gameserver.network.clientpackets;

import org.syphercore.Config;
import org.syphercore.gameserver.enums.PlayerCondOverride;
import org.syphercore.gameserver.model.World;
import org.syphercore.gameserver.model.WorldObject;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.effects.AbstractEffect;
import org.syphercore.gameserver.model.skill.AbnormalType;
import org.syphercore.gameserver.model.skill.BuffInfo;
import org.syphercore.gameserver.network.PacketLogger;
import org.syphercore.gameserver.network.SystemMessageId;
import org.syphercore.gameserver.network.serverpackets.ActionFailed;

public class Action extends ClientPacket {
	private int _objectId;
	@SuppressWarnings("unused") private int _originX;
	@SuppressWarnings("unused") private int _originY;
	@SuppressWarnings("unused") private int _originZ;
	private int _actionId;

	protected @Override void readImpl() {
		_objectId = readInt(); // Target object Identifier
		_originX = readInt();
		_originY = readInt();
		_originZ = readInt();
		_actionId = readByte(); // Action identifier : 0-Simple click, 1-Shift click
	}

	protected @Override void runImpl() {
		if (!getClient().getFloodProtectors().canPerformPlayerAction())
			return;
		final Player player = getPlayer();
		if (player == null)
			return;
		if (player.inObserverMode()) {
			player.sendPacket(SystemMessageId.OBSERVERS_CANNOT_PARTICIPATE);
			player.sendPacket(ActionFailed.STATIC_PACKET);
			return;
		}
		final BuffInfo info = player.getEffectList().getFirstBuffInfoByAbnormalType(AbnormalType.BOT_PENALTY);
		if (info != null) {
			for (final AbstractEffect effect : info.getEffects()) {
				if (!effect.checkCondition(-4)) {
					player.sendPacket(SystemMessageId.YOU_HAVE_BEEN_REPORTED_AS_AN_ILLEGAL_PROGRAM_USER_SO_YOUR_ACTIONS_HAVE_BEEN_RESTRICTED);
					player.sendPacket(ActionFailed.STATIC_PACKET);
					return;
				}
			}
		}
		final WorldObject obj;
		if (player.getTargetId() == _objectId) {
			obj = player.getTarget();
		}
		else if (player.isInAirShip() && player.getAirShip().getHelmObjectId() == _objectId) {
			obj = player.getAirShip();
		}
		else {
			obj = World.getInstance().findObject(_objectId);
		}
		// If object requested does not exist, add warn msg into logs
		if ((obj == null) || ((!obj.isTargetable() || player.isTargetingDisabled()) && !player.canOverrideCond(PlayerCondOverride.TARGET_ALL))) {
			player.sendPacket(ActionFailed.STATIC_PACKET);
			return;
		}
		// Players can't interact with objects in the other instances
		if (obj.getInstanceWorld() != player.getInstanceWorld()) {
			player.sendPacket(ActionFailed.STATIC_PACKET);
			return;
		}
		// Only GMs can directly interact with invisible characters
		if (!obj.isVisibleFor(player)) {
			player.sendPacket(ActionFailed.STATIC_PACKET);
			return;
		}
		// Check if the target is valid, if the player haven't a shop or isn't the requester of a transaction (ex : FriendInvite, JoinAlly, JoinParty...)
		if (player.getActiveRequester() != null) {
			// Actions prohibited when in trade
			player.sendPacket(ActionFailed.STATIC_PACKET);
			return;
		}
		player.onActionRequest();
		switch (_actionId) {
			case 0 -> obj.onAction(player);
			case 1 -> {
				if (!player.isGM() && (!(obj.isNpc() && Config.ALT_GAME_VIEWNPC) || obj.isFakePlayer())) {
					obj.onAction(player, false);
					return;
				}
				obj.onActionShift(player);
			}
			default -> {
				// Invalid action detected (probably client cheating), log this
				PacketLogger.warning(getClass().getSimpleName() + ": Character: " + player.getName() + " requested invalid action: " + _actionId);
				player.sendPacket(ActionFailed.STATIC_PACKET);
			}
		}
	}
}