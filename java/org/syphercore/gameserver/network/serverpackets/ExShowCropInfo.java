package org.syphercore.gameserver.network.serverpackets;

import java.util.List;

import org.syphercore.commons.network.WritableBuffer;
import org.syphercore.gameserver.instancemanager.CastleManorManager;
import org.syphercore.gameserver.model.CropProcure;
import org.syphercore.gameserver.model.SeedTemplate;
import org.syphercore.gameserver.network.GameClient;
import org.syphercore.gameserver.network.ServerPackets;

public class ExShowCropInfo extends ServerPacket
{
	private final List<CropProcure> _crops;
	private final int _manorId;
	private final boolean _hideButtons;
	
	public ExShowCropInfo(int manorId, boolean nextPeriod, boolean hideButtons)
	{
		_manorId = manorId;
		_hideButtons = hideButtons;
		final CastleManorManager manor = CastleManorManager.getInstance();
		_crops = (nextPeriod && !manor.isManorApproved()) ? null : manor.getCropProcure(manorId, nextPeriod);
	}
	
	@Override
	public void writeImpl(GameClient client, WritableBuffer buffer)
	{
		ServerPackets.EX_SHOW_CROP_INFO.writeId(this, buffer);
		buffer.writeByte(_hideButtons); // Hide "Crop Sales" button
		buffer.writeInt(_manorId); // Manor ID
		buffer.writeInt(0);
		if (_crops != null)
		{
			buffer.writeInt(_crops.size());
			for (CropProcure crop : _crops)
			{
				buffer.writeInt(crop.getId()); // Crop id
				buffer.writeLong(crop.getAmount()); // Buy residual
				buffer.writeLong(crop.getStartAmount()); // Buy
				buffer.writeLong(crop.getPrice()); // Buy price
				buffer.writeByte(crop.getReward()); // Reward
				final SeedTemplate seed = CastleManorManager.getInstance().getSeedByCrop(crop.getId());
				if (seed == null)
				{
					buffer.writeInt(0); // Seed level
					buffer.writeByte(1); // Reward 1
					buffer.writeInt(0); // Reward 1 - item id
					buffer.writeByte(1); // Reward 2
					buffer.writeInt(0); // Reward 2 - item id
				}
				else
				{
					buffer.writeInt(seed.getLevel()); // Seed level
					buffer.writeByte(1); // Reward 1
					buffer.writeInt(seed.getReward(1)); // Reward 1 - item id
					buffer.writeByte(1); // Reward 2
					buffer.writeInt(seed.getReward(2)); // Reward 2 - item id
				}
			}
		}
	}
}