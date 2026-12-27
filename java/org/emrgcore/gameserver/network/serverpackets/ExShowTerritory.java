package org.emrgcore.gameserver.network.serverpackets;

import java.util.ArrayList;
import java.util.List;

import org.emrgcore.commons.network.WritableBuffer;
import org.emrgcore.gameserver.model.interfaces.ILocational;
import org.emrgcore.gameserver.network.GameClient;
import org.emrgcore.gameserver.network.ServerPackets;

/**
 * Note: <b>There is known issue with this packet, it cannot be removed unless game client is restarted!</b>
 */
public class ExShowTerritory extends ServerPacket
{
	private final int _minZ;
	private final int _maxZ;
	private final List<ILocational> _vertices = new ArrayList<>();
	
	public ExShowTerritory(int minZ, int maxZ)
	{
		_minZ = minZ;
		_maxZ = maxZ;
	}
	
	public void addVertice(ILocational loc)
	{
		_vertices.add(loc);
	}
	
	@Override
	public void writeImpl(GameClient client, WritableBuffer buffer)
	{
		ServerPackets.EX_SHOW_TERRITORY.writeId(this, buffer);
		buffer.writeInt(_vertices.size());
		buffer.writeInt(_minZ);
		buffer.writeInt(_maxZ);
		for (ILocational loc : _vertices)
		{
			buffer.writeInt(loc.getX());
			buffer.writeInt(loc.getY());
		}
	}
}
