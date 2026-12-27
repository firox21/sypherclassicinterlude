package org.emrgcore.gameserver.network.serverpackets;

import org.emrgcore.commons.network.WritableBuffer;
import org.emrgcore.Config;
import org.emrgcore.gameserver.model.actor.Player;
import org.emrgcore.gameserver.network.GameClient;
import org.emrgcore.gameserver.network.ServerPackets;

public class ExVitalityEffectInfo extends ServerPacket
{
	private final int _vitalityBonus;
	private final int _vitalityItemsRemaining;
	private final int _points;
	
	public ExVitalityEffectInfo(Player player)
	{
		_points = player.getVitalityPoints();
		_vitalityBonus = (int) player.getStat().getVitalityExpBonus() * 100;
		_vitalityItemsRemaining = Config.VITALITY_MAX_ITEMS_ALLOWED - player.getVitalityItemsUsed();
	}
	
	@Override
	public void writeImpl(GameClient client, WritableBuffer buffer)
	{
		ServerPackets.EX_VITALITY_EFFECT_INFO.writeId(this, buffer);
		buffer.writeInt(_points);
		buffer.writeInt(_vitalityBonus); // Vitality Bonus
		buffer.writeShort(0); // Vitality additional bonus in %
		buffer.writeShort(_vitalityItemsRemaining); // How much vitality items remaining for use
		buffer.writeShort(Config.VITALITY_MAX_ITEMS_ALLOWED); // Max number of items for use
	}
}