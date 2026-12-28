package org.syphercore.gameserver.network.serverpackets;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;

import org.syphercore.commons.network.WritableBuffer;
import org.syphercore.gameserver.network.GameClient;

/**
 * This class is made to create packets with any format
 */
public class AdminForgePacket extends ServerPacket
{
	private final List<Part> _parts = new ArrayList<>();
	
	private static class Part
	{
		public byte b;
		public String str;
		
		public Part(byte bb, String string)
		{
			b = bb;
			str = string;
		}
	}
	
	@Override
	public void writeImpl(GameClient client, WritableBuffer buffer)
	{
		for (Part p : _parts)
		{
			generate(p.b, p.str, buffer);
		}
	}
	
	/**
	 * @param type
	 * @param value
	 * @param buffer
	 * @return
	 */
	public boolean generate(byte type, String value, WritableBuffer buffer)
	{
		if ((type == 'C') || (type == 'c'))
		{
			buffer.writeByte(Integer.decode(value));
			return true;
		}
		else if ((type == 'D') || (type == 'd'))
		{
			buffer.writeInt(Integer.decode(value));
			return true;
		}
		else if ((type == 'H') || (type == 'h'))
		{
			buffer.writeShort(Integer.decode(value));
			return true;
		}
		else if ((type == 'F') || (type == 'f'))
		{
			buffer.writeDouble(Double.parseDouble(value));
			return true;
		}
		else if ((type == 'S') || (type == 's'))
		{
			buffer.writeString(value);
			return true;
		}
		else if ((type == 'B') || (type == 'b') || (type == 'X') || (type == 'x'))
		{
			buffer.writeBytes(new BigInteger(value).toByteArray());
			return true;
		}
		else if ((type == 'Q') || (type == 'q'))
		{
			buffer.writeLong(Long.decode(value));
			return true;
		}
		return false;
	}
	
	public void addPart(byte b, String string)
	{
		_parts.add(new Part(b, string));
	}
}