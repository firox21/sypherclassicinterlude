package org.syphercore.gameserver.network.clientpackets;

import java.nio.BufferUnderflowException;

import org.syphercore.commons.network.ReadablePacket;
import org.syphercore.commons.util.CommonUtil;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.network.GameClient;
import org.syphercore.gameserver.network.PacketLogger;

public abstract class ClientPacket extends ReadablePacket<GameClient>
{
	@Override
	public boolean read()
	{
		try
		{
			readImpl();
			return true;
		}
		catch (Exception e)
		{
			PacketLogger.warning("Client: " + getClient() + " - Failed reading: " + getClass().getSimpleName() + " ; " + e.getMessage());
			if (!isExpectedMalformedRead(e))
			{
				PacketLogger.warning(CommonUtil.getStackTrace(e));
			}
		}
		return false;
	}
	
	protected abstract void readImpl();
	
	private static boolean isExpectedMalformedRead(Exception e)
	{
		return (e instanceof BufferUnderflowException) || (e instanceof IndexOutOfBoundsException);
	}
	
	@Override
	public void run()
	{
		try
		{
			runImpl();
		}
		catch (Exception e)
		{
			PacketLogger.warning("Client: " + getClient() + " - Failed running: " + getClass().getSimpleName() + " ; " + e.getMessage());
			PacketLogger.warning(CommonUtil.getStackTrace(e));
			
			// In case of EnterWorld error kick player from game.
			if (this instanceof EnterWorld)
			{
				getClient().closeNow();
			}
		}
	}
	
	protected abstract void runImpl();
	
	/**
	 * @return the active player if exist, otherwise null.
	 */
	protected Player getPlayer()
	{
		return getClient().getPlayer();
	}
}
