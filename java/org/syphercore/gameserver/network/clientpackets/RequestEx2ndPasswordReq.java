package org.syphercore.gameserver.network.clientpackets;

import org.syphercore.gameserver.data.xml.SecondaryAuthData;
import org.syphercore.gameserver.network.GameClient;
import org.syphercore.gameserver.network.serverpackets.Ex2ndPasswordAck;
import org.syphercore.gameserver.security.SecondaryPasswordAuth;

/**
 * (ch)cS{S} c: change pass? S: current password S: new password
 */
public class RequestEx2ndPasswordReq extends ClientPacket
{
	private int _changePass;
	private String _password;
	private String _newPassword;
	
	@Override
	protected void readImpl()
	{
		_changePass = readByte();
		_password = readString();
		if (_changePass == 2)
		{
			_newPassword = readString();
		}
	}
	
	@Override
	protected void runImpl()
	{
		if (!SecondaryAuthData.getInstance().isEnabled())
		{
			return;
		}
		
		final GameClient client = getClient();
		final SecondaryPasswordAuth secondAuth = client.getSecondaryAuth();
		boolean success = false;
		if ((_changePass == 0) && !secondAuth.passwordExist())
		{
			success = secondAuth.savePassword(_password);
		}
		else if ((_changePass == 2) && secondAuth.passwordExist())
		{
			success = secondAuth.changePassword(_password, _newPassword);
		}
		
		if (success)
		{
			client.sendPacket(new Ex2ndPasswordAck(_changePass, Ex2ndPasswordAck.SUCCESS));
		}
	}
}
