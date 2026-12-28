package org.syphercore.loginserver.network.clientpackets;

import java.util.logging.Level;
import java.util.logging.Logger;

import org.syphercore.commons.network.ReadablePacket;
import org.syphercore.loginserver.network.LoginClient;

public abstract class LoginClientPacket extends ReadablePacket<LoginClient>
{
	private static final Logger LOGGER = Logger.getLogger(LoginClientPacket.class.getName());
	
	@Override
	protected boolean read()
	{
		try
		{
			return readImpl();
		}
		catch (Exception e)
		{
			LOGGER.log(Level.SEVERE, "ERROR READING: " + getClass().getSimpleName() + ": " + e.getMessage(), e);
			return false;
		}
	}
	
	protected abstract boolean readImpl();
}
