package org.syphercore.gameserver.network.serverpackets;

import java.util.ArrayList;
import java.util.List;

import org.syphercore.Config;
import org.syphercore.commons.network.WritableBuffer;
import org.syphercore.gameserver.model.BuffLock;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.skill.AbnormalType;
import org.syphercore.gameserver.model.skill.BuffInfo;
import org.syphercore.gameserver.network.GameClient;
import org.syphercore.gameserver.network.ServerPackets;

public class AbnormalStatusUpdate extends ServerPacket
{
	private final List<BuffInfo> _effects = new ArrayList<>();
	
	public void addSkill(BuffInfo info)
	{
		if (!info.getSkill().isHealingPotionSkill())
		{
			_effects.add(info);
		}
	}
	
	@Override
	public void writeImpl(GameClient client, WritableBuffer buffer)
	{
		ServerPackets.ABNORMAL_STATUS_UPDATE.writeId(this, buffer);
		// Count only what is written: a buff can stop being in use before the packet is sent.
		final List<BuffInfo> effects = _effects.stream().filter(info -> (info != null) && info.isInUse()).toList();
		final Player player = client.getPlayer();
		final int lockIcon = player == null ? 0 : BuffLock.of(player).getIconSkillId();
		buffer.writeShort(effects.size() + (lockIcon > 0 ? 1 : 0));
		for (BuffInfo info : effects)
		{
			buffer.writeInt(info.getSkill().getDisplayId());
			buffer.writeShort(info.getSkill().getDisplayLevel());
			if (Config.ABNORMAL_SEND_SUB_LEVEL)
			{
				buffer.writeShort(info.getSkill().getSubLevel());
			}
			buffer.writeInt(info.getSkill().getAbnormalType().getClientId());
			writeOptionalInt(info.getSkill().isAura() || info.getSkill().isToggle() ? -1 : info.getTime(), buffer);
		}
		
		if (lockIcon > 0)
		{
			buffer.writeInt(lockIcon);
			buffer.writeShort(1);
			if (Config.ABNORMAL_SEND_SUB_LEVEL)
			{
				buffer.writeShort(0);
			}
			buffer.writeInt(AbnormalType.NONE.getClientId());
			writeOptionalInt(-1, buffer);
		}
	}
}
