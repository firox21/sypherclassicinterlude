package org.emrgcore.gameserver.network.serverpackets;

import java.util.List;

import org.emrgcore.commons.network.WritableBuffer;
import org.emrgcore.gameserver.instancemanager.CastleManorManager;
import org.emrgcore.gameserver.model.SeedTemplate;
import org.emrgcore.gameserver.network.GameClient;
import org.emrgcore.gameserver.network.ServerPackets;

public class ExShowManorDefaultInfo extends ServerPacket
{
	private final List<SeedTemplate> _crops;
	private final boolean _hideButtons;
	
	public ExShowManorDefaultInfo(boolean hideButtons)
	{
		_crops = CastleManorManager.getInstance().getCrops();
		_hideButtons = hideButtons;
	}
	
	@Override
	public void writeImpl(GameClient client, WritableBuffer buffer)
	{
		ServerPackets.EX_SHOW_MANOR_DEFAULT_INFO.writeId(this, buffer);
		buffer.writeByte(_hideButtons); // Hide "Seed Purchase" and "Crop Sales" buttons
		buffer.writeInt(_crops.size());
		for (SeedTemplate crop : _crops)
		{
			buffer.writeInt(crop.getCropId()); // crop Id
			buffer.writeInt(crop.getLevel()); // level
			buffer.writeInt(crop.getSeedReferencePrice()); // seed price
			buffer.writeInt(crop.getCropReferencePrice()); // crop price
			buffer.writeByte(1); // Reward 1 type
			buffer.writeInt(crop.getReward(1)); // Reward 1 itemId
			buffer.writeByte(1); // Reward 2 type
			buffer.writeInt(crop.getReward(2)); // Reward 2 itemId
		}
	}
}