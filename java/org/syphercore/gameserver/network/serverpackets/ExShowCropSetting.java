package org.syphercore.gameserver.network.serverpackets;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import org.syphercore.commons.network.WritableBuffer;
import org.syphercore.gameserver.instancemanager.CastleManorManager;
import org.syphercore.gameserver.model.CropProcure;
import org.syphercore.gameserver.model.SeedTemplate;
import org.syphercore.gameserver.network.GameClient;
import org.syphercore.gameserver.network.ServerPackets;

public class ExShowCropSetting extends ServerPacket
{
	private final int _manorId;
	private final Set<SeedTemplate> _seeds;
	private final Map<Integer, CropProcure> _current = new HashMap<>();
	private final Map<Integer, CropProcure> _next = new HashMap<>();
	
	public ExShowCropSetting(int manorId)
	{
		final CastleManorManager manor = CastleManorManager.getInstance();
		_manorId = manorId;
		_seeds = manor.getSeedsForCastle(_manorId);
		for (SeedTemplate s : _seeds)
		{
			// Current period
			CropProcure cp = manor.getCropProcure(manorId, s.getCropId(), false);
			if (cp != null)
			{
				_current.put(s.getCropId(), cp);
			}
			// Next period
			cp = manor.getCropProcure(manorId, s.getCropId(), true);
			if (cp != null)
			{
				_next.put(s.getCropId(), cp);
			}
		}
	}
	
	@Override
	public void writeImpl(GameClient client, WritableBuffer buffer)
	{
		ServerPackets.EX_SHOW_CROP_SETTING.writeId(this, buffer);
		buffer.writeInt(_manorId); // manor id
		buffer.writeInt(_seeds.size()); // size
		for (SeedTemplate s : _seeds)
		{
			buffer.writeInt(s.getCropId()); // crop id
			buffer.writeInt(s.getLevel()); // seed level
			buffer.writeByte(1);
			buffer.writeInt(s.getReward(1)); // reward 1 id
			buffer.writeByte(1);
			buffer.writeInt(s.getReward(2)); // reward 2 id
			buffer.writeInt(s.getCropLimit()); // next sale limit
			buffer.writeInt(0); // ???
			buffer.writeInt(s.getCropMinPrice()); // min crop price
			buffer.writeInt(s.getCropMaxPrice()); // max crop price
			// Current period
			if (_current.containsKey(s.getCropId()))
			{
				final CropProcure cp = _current.get(s.getCropId());
				buffer.writeLong(cp.getStartAmount()); // buy
				buffer.writeLong(cp.getPrice()); // price
				buffer.writeByte(cp.getReward()); // reward
			}
			else
			{
				buffer.writeLong(0);
				buffer.writeLong(0);
				buffer.writeByte(0);
			}
			// Next period
			if (_next.containsKey(s.getCropId()))
			{
				final CropProcure cp = _next.get(s.getCropId());
				buffer.writeLong(cp.getStartAmount()); // buy
				buffer.writeLong(cp.getPrice()); // price
				buffer.writeByte(cp.getReward()); // reward
			}
			else
			{
				buffer.writeLong(0);
				buffer.writeLong(0);
				buffer.writeByte(0);
			}
		}
		_next.clear();
		_current.clear();
	}
}