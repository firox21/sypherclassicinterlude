package org.emrgcore.gameserver.network.serverpackets.shuttle;

import java.util.List;

import org.emrgcore.commons.network.WritableBuffer;
import org.emrgcore.gameserver.model.Location;
import org.emrgcore.gameserver.model.actor.instance.Shuttle;
import org.emrgcore.gameserver.model.shuttle.ShuttleStop;
import org.emrgcore.gameserver.network.GameClient;
import org.emrgcore.gameserver.network.ServerPackets;
import org.emrgcore.gameserver.network.serverpackets.ServerPacket;

public class ExShuttleInfo extends ServerPacket
{
	private final Shuttle _shuttle;
	private final List<ShuttleStop> _stops;
	
	public ExShuttleInfo(Shuttle shuttle)
	{
		_shuttle = shuttle;
		_stops = shuttle.getStops();
	}
	
	@Override
	public void writeImpl(GameClient client, WritableBuffer buffer)
	{
		ServerPackets.EX_SHUTTLE_INFO.writeId(this, buffer);
		buffer.writeInt(_shuttle.getObjectId());
		buffer.writeInt(_shuttle.getX());
		buffer.writeInt(_shuttle.getY());
		buffer.writeInt(_shuttle.getZ());
		buffer.writeInt(_shuttle.getHeading());
		buffer.writeInt(_shuttle.getId());
		buffer.writeInt(_stops.size());
		for (ShuttleStop stop : _stops)
		{
			buffer.writeInt(stop.getId());
			for (Location loc : stop.getDimensions())
			{
				buffer.writeInt(loc.getX());
				buffer.writeInt(loc.getY());
				buffer.writeInt(loc.getZ());
			}
			buffer.writeInt(stop.isDoorOpen());
			buffer.writeInt(stop.hasDoorChanged());
		}
	}
}
