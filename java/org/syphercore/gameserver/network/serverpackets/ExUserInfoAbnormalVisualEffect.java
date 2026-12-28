package org.syphercore.gameserver.network.serverpackets;

import java.util.Set;

import org.syphercore.commons.network.WritableBuffer;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.skill.AbnormalVisualEffect;
import org.syphercore.gameserver.network.GameClient;
import org.syphercore.gameserver.network.ServerPackets;

public class ExUserInfoAbnormalVisualEffect extends ServerPacket {
	private final Player _player;

	public ExUserInfoAbnormalVisualEffect(final Player player) {
		_player = player;
	}

	public @Override void writeImpl(final GameClient client, final WritableBuffer buffer) {
		ServerPackets.EX_USER_INFO_ABNORMAL_VISUAL_EFFECT.writeId(this, buffer);
		buffer.writeInt(_player.getObjectId());
		buffer.writeInt(_player.getTransformationId());
		final Set<AbnormalVisualEffect> abnormalVisualEffects = _player.getEffectList().getCurrentAbnormalVisualEffects();
		final boolean isInvisible = _player.isInvisible();
		buffer.writeInt(abnormalVisualEffects.size() + (isInvisible ? 1 : 0));
		for (final AbnormalVisualEffect abnormalVisualEffect : abnormalVisualEffects) {
			buffer.writeShort(abnormalVisualEffect.getClientId());
		}
		if (isInvisible) {
			buffer.writeShort(AbnormalVisualEffect.STEALTH.getClientId());
		}
	}
}