package org.emrgcore.gameserver.network.clientpackets;

import org.emrgcore.gameserver.data.xml.SecondaryAuthData;

/**
 * Format: (ch)S S: numerical password
 */
public class RequestEx2ndPasswordVerify extends ClientPacket
{
	private String _password;
	
	@Override
	protected void readImpl()
	{
		_password = readString();
	}
	
	@Override
	protected void runImpl()
	{
		if (!SecondaryAuthData.getInstance().isEnabled())
		{
			return;
		}
		
		getClient().getSecondaryAuth().checkPassword(_password, false);
	}
}
