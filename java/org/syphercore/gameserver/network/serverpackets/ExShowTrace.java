package org.syphercore.gameserver.network.serverpackets;

import java.util.ArrayList;
import java.util.List;

import org.syphercore.commons.network.WritableBuffer;
import org.syphercore.gameserver.model.Location;
import org.syphercore.gameserver.model.interfaces.ILocational;
import org.syphercore.gameserver.network.GameClient;
import org.syphercore.gameserver.network.ServerPackets;

/**
 * This packet shows the mouse click particle for 30 seconds on every location.
 */
public class ExShowTrace extends ServerPacket
{
	private final List<Location> _locations = new ArrayList<>();
	
	public void addLocation(int x, int y, int z)
	{
		_locations.add(new Location(x, y, z));
	}
	
	public void addLocation(ILocational loc)
	{
		addLocation(loc.getX(), loc.getY(), loc.getZ());
	}
	
	@Override
	public void writeImpl(GameClient client, WritableBuffer buffer)
	{
		ServerPackets.EX_SHOW_TRACE.writeId(this, buffer);
		buffer.writeShort(0); // type broken in H5
		buffer.writeInt(0); // time broken in H5
		buffer.writeShort(_locations.size());
		for (Location loc : _locations)
		{
			buffer.writeInt(loc.getX());
			buffer.writeInt(loc.getY());
			buffer.writeInt(loc.getZ());
		}
	}
}
