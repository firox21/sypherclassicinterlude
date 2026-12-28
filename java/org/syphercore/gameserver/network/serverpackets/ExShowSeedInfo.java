package org.syphercore.gameserver.network.serverpackets;

import java.util.List;

import org.syphercore.commons.network.WritableBuffer;
import org.syphercore.gameserver.instancemanager.CastleManorManager;
import org.syphercore.gameserver.model.SeedTemplate;
import org.syphercore.gameserver.model.SeedProduction;
import org.syphercore.gameserver.network.GameClient;
import org.syphercore.gameserver.network.ServerPackets;

public class ExShowSeedInfo extends ServerPacket
{
	private final List<SeedProduction> _seeds;
	private final int _manorId;
	private final boolean _hideButtons;
	
	public ExShowSeedInfo(int manorId, boolean nextPeriod, boolean hideButtons)
	{
		_manorId = manorId;
		_hideButtons = hideButtons;
		final CastleManorManager manor = CastleManorManager.getInstance();
		_seeds = (nextPeriod && !manor.isManorApproved()) ? null : manor.getSeedProduction(manorId, nextPeriod);
	}
	
	@Override
	public void writeImpl(GameClient client, WritableBuffer buffer)
	{
		ServerPackets.EX_SHOW_SEED_INFO.writeId(this, buffer);
		buffer.writeByte(_hideButtons); // Hide "Seed Purchase" button
		buffer.writeInt(_manorId); // Manor ID
		buffer.writeInt(0); // Unknown
		if (_seeds == null)
		{
			buffer.writeInt(0);
			return;
		}
		buffer.writeInt(_seeds.size());
		for (SeedProduction seed : _seeds)
		{
			buffer.writeInt(seed.getId()); // Seed id
			buffer.writeLong(seed.getAmount()); // Left to buy
			buffer.writeLong(seed.getStartAmount()); // Started amount
			buffer.writeLong(seed.getPrice()); // Sell Price
			final SeedTemplate s = CastleManorManager.getInstance().getSeed(seed.getId());
			if (s == null)
			{
				buffer.writeInt(0); // Seed level
				buffer.writeByte(1); // Reward 1
				buffer.writeInt(0); // Reward 1 - item id
				buffer.writeByte(1); // Reward 2
				buffer.writeInt(0); // Reward 2 - item id
			}
			else
			{
				buffer.writeInt(s.getLevel()); // Seed level
				buffer.writeByte(1); // Reward 1
				buffer.writeInt(s.getReward(1)); // Reward 1 - item id
				buffer.writeByte(1); // Reward 2
				buffer.writeInt(s.getReward(2)); // Reward 2 - item id
			}
		}
	}
}