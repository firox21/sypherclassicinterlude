package org.syphercore.gameserver.network.clientpackets;

import org.syphercore.gameserver.data.xml.SkillData;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.skill.CommonSkill;
import org.syphercore.gameserver.model.skill.Skill;
import org.syphercore.gameserver.network.SystemMessageId;
import org.syphercore.gameserver.network.serverpackets.ActionFailed;

public class RequestMagicSkillUse extends ClientPacket {
	private int _magicId;
	private boolean _ctrlPressed;
	private boolean _shiftPressed;

	protected @Override void readImpl() {
		_magicId = readInt(); // Identifier of the used skill
		_ctrlPressed = readInt() != 0; // True if it's a ForceAttack : Ctrl pressed
		_shiftPressed = readByte() != 0; // True if Shift pressed
	}

	protected @Override void runImpl() {
		// Get the current Player of the player
		final Player player = getPlayer();
		if (player == null)
			return;

		// Get the level of the used skill
		Skill skill = player.getKnownSkill(_magicId);
		if (skill == null) {
			if (_magicId != CommonSkill.HAIR_ACCESSORY_SET.getId() && (_magicId <= 1565 || _magicId >= 1570)) {
				player.sendPacket(ActionFailed.STATIC_PACKET);
				// if (_magicId > 0)
				// {
				// PacketLogger.warning("Skill Id " + _magicId + " not found in player: " + player);
				// }
				return;
			}
			skill = SkillData.getInstance().getSkill(_magicId, 1);
		}

		// Skill is blocked from player use.
		if (skill.isBlockActionUseSkill()) {
			player.sendPacket(ActionFailed.STATIC_PACKET);
			return;
		}

		// Avoid Use of Skills in AirShip.
		if (player.isInAirShip()) {
			player.sendPacket(SystemMessageId.THIS_ACTION_IS_PROHIBITED_WHILE_MOUNTED_OR_ON_AN_AIRSHIP);
			player.sendPacket(ActionFailed.STATIC_PACKET);
			return;
		}

		player.onActionRequest();

		player.useMagic(skill, null, player.isCombatModeActive() || _ctrlPressed, _shiftPressed);
	}
}