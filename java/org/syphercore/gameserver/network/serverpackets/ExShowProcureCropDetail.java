package org.syphercore.gameserver.network.serverpackets;

import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;

import org.syphercore.commons.network.WritableBuffer;
import org.syphercore.gameserver.instancemanager.CastleManager;
import org.syphercore.gameserver.instancemanager.CastleManorManager;
import org.syphercore.gameserver.model.CropProcure;
import org.syphercore.gameserver.model.siege.Castle;
import org.syphercore.gameserver.network.GameClient;
import org.syphercore.gameserver.network.ServerPackets;

public class ExShowProcureCropDetail extends ServerPacket
{
	private final int _cropId;
	private final Map<Integer, CropProcure> _castleCrops = new HashMap<>();
	
	public ExShowProcureCropDetail(int cropId)
	{
		_cropId = cropId;
		for (Castle c : CastleManager.getInstance().getCastles())
		{
			final CropProcure cropItem = CastleManorManager.getInstance().getCropProcure(c.getResidenceId(), cropId, false);
			if ((cropItem != null) && (cropItem.getAmount() > 0))
			{
				_castleCrops.put(c.getResidenceId(), cropItem);
			}
		}
	}
	
	@Override
	public void writeImpl(GameClient client, WritableBuffer buffer)
	{
		ServerPackets.EX_SHOW_PROCURE_CROP_DETAIL.writeId(this, buffer);
		buffer.writeInt(_cropId); // crop id
		buffer.writeInt(_castleCrops.size()); // size
		for (Entry<Integer, CropProcure> entry : _castleCrops.entrySet())
		{
			final CropProcure crop = entry.getValue();
			buffer.writeInt(entry.getKey()); // manor name
			buffer.writeLong(crop.getAmount()); // buy residual
			buffer.writeLong(crop.getPrice()); // buy price
			buffer.writeByte(crop.getReward()); // reward type
		}
	}
}
