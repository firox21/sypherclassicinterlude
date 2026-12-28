package org.syphercore.gameserver.network.clientpackets;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Arrays;

import org.syphercore.gameserver.network.PacketLogger;

/**
 * Format: c dddd
 */
public class GameGuardReply extends ClientPacket
{
	private static final byte[] VALID =
	{
		(byte) 0x88,
		0x40,
		0x1c,
		(byte) 0xa7,
		(byte) 0x83,
		0x42,
		(byte) 0xe9,
		0x15,
		(byte) 0xde,
		(byte) 0xc3,
		0x68,
		(byte) 0xf6,
		0x2d,
		0x23,
		(byte) 0xf1,
		0x3f,
		(byte) 0xee,
		0x68,
		0x5b,
		(byte) 0xc5,
	};
	
	private final byte[] _reply = new byte[8];
	
	@Override
	protected void readImpl()
	{
		_reply[0] = readByte();
		_reply[1] = readByte();
		_reply[2] = readByte();
		_reply[3] = readByte();
		readInt();
		_reply[4] = readByte();
		_reply[5] = readByte();
		_reply[6] = readByte();
		_reply[7] = readByte();
	}
	
	@Override
	protected void runImpl()
	{
		try
		{
			final MessageDigest md = MessageDigest.getInstance("SHA");
			final byte[] result = md.digest(_reply);
			if (Arrays.equals(result, VALID))
			{
				getClient().setGameGuardOk(true);
			}
		}
		catch (NoSuchAlgorithmException e)
		{
			PacketLogger.warning(getClass().getSimpleName() + ": " + e.getMessage());
		}
	}
}
