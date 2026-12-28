package org.syphercore.gameserver.network.clientpackets;


import org.syphercore.gameserver.LoginServerThread;
import org.syphercore.gameserver.LoginServerThread.SessionKey;
import org.syphercore.gameserver.network.GameClient;
import org.syphercore.gameserver.network.PacketLogger;

public class AuthLogin extends ClientPacket
{
	private static final int CHAR_SIZE = Short.BYTES;
	private static final int SESSION_KEYS_SIZE = 4 * Integer.BYTES;
	private static final int MIN_PAYLOAD_SIZE = CHAR_SIZE + SESSION_KEYS_SIZE;

	private String _loginName;
	private int _playKey1;
	private int _playKey2;
	private int _loginKey1;
	private int _loginKey2;
	
	@Override
	public boolean read()
	{
		if (!parse())
		{
			PacketLogger.warning("Client: " + getClient() + " - Rejected malformed AuthLogin (remaining=" + remaining() + " bytes, expected>=" + MIN_PAYLOAD_SIZE + ")");
			getClient().closeNow();
			return false;
		}
		return true;
	}
	
	@Override
	protected void readImpl()
	{
	}
	
	private boolean parse()
	{
		if (remaining() < MIN_PAYLOAD_SIZE)
		{
			return false;
		}
		
		final String loginName = readNullTerminatedString();
		if ((loginName == null) || (remaining() < SESSION_KEYS_SIZE))
		{
			return false;
		}
		
		_loginName = loginName.toLowerCase();
		_playKey2 = readInt();
		_playKey1 = readInt();
		_loginKey1 = readInt();
		_loginKey2 = readInt();
		return true;
	}
	
	private String readNullTerminatedString()
	{
		final StringBuilder result = new StringBuilder();
		while (remaining() >= CHAR_SIZE)
		{
			final int charId = readShort();
			if (charId == 0)
			{
				return result.toString();
			}
			result.append((char) charId);
		}
		return null;
	}
	
	@Override
	protected void runImpl()
	{
		final GameClient client = getClient();
		if (_loginName.isEmpty() || !client.isProtocolOk())
		{
			client.closeNow();
			return;
		}
		
		// Avoid potential exploits.
		if (client.getAccountName() == null)
		{
			// Preventing duplicate login in case client login server socket was disconnected or this packet was not sent yet.
			if (LoginServerThread.getInstance().addGameServerLogin(_loginName, client))
			{
				client.setAccountName(_loginName);
				final SessionKey key = new SessionKey(_loginKey1, _loginKey2, _playKey1, _playKey2);
				// client.setSessionId(key);
				LoginServerThread.getInstance().addWaitingClientAndSendRequest(_loginName, client, key);
			}
			else
			{
				client.close(null);
			}
		}
	}
}
