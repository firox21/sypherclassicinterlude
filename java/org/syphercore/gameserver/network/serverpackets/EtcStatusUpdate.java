package org.syphercore.gameserver.network.serverpackets;

import org.syphercore.commons.network.WritableBuffer;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.zone.ZoneId;
import org.syphercore.gameserver.network.GameClient;
import org.syphercore.gameserver.network.ServerPackets;

public class EtcStatusUpdate extends ServerPacket
{
	private final Player _player;
	private int _mask;
	
	public EtcStatusUpdate(Player player)
	{
		_player = player;
		_mask = _player.getMessageRefusal() || _player.isChatBanned() || _player.isSilenceMode() ? 1 : 0;
		_mask |= _player.isInsideZone(ZoneId.DANGER_AREA) ? 2 : 0;
		_mask |= _player.hasCharmOfCourage() ? 4 : 0;
	}
	
	@Override
	public void writeImpl(GameClient client, WritableBuffer buffer)
	{
		ServerPackets.ETC_STATUS_UPDATE.writeId(this, buffer);
		buffer.writeByte(_player.getCharges()); // 1-7 increase force, level
		buffer.writeInt(_player.getWeightPenalty()); // 1-4 weight penalty, level (1=50%, 2=66.6%, 3=80%, 4=100%)
		buffer.writeByte(_player.getExpertiseWeaponPenalty()); // Weapon Grade Penalty [1-4]
		buffer.writeByte(_player.getExpertiseArmorPenalty()); // Armor Grade Penalty [1-4]
		buffer.writeByte(0); // Death Penalty [1-15, 0 = disabled)], not used anymore in Ertheia
		buffer.writeByte(_player.getChargedSouls());
		buffer.writeByte(_mask);
	}
}
