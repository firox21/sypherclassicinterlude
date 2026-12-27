package org.emrgcore.gameserver.network.clientpackets.settings;

import org.emrgcore.Config;
import org.emrgcore.gameserver.model.actor.Player;
import org.emrgcore.gameserver.model.variables.PlayerVariables;
import org.emrgcore.gameserver.network.ConnectionState;
import org.emrgcore.gameserver.network.clientpackets.ClientPacket;

/**
 * Request Save Key Mapping client 
 */
public class RequestSaveKeyMapping extends ClientPacket
{
	public static final String SPLIT_VAR = "	";
	
	private byte[] _uiKeyMapping;
	
	@Override
	protected void readImpl()
	{
		final int dataSize = readInt();
		if (dataSize > 0)
		{
			_uiKeyMapping = readBytes(dataSize);
		}
	}
	
	@Override
	protected void runImpl()
	{
		final Player player = getPlayer();
		if (!Config.STORE_UI_SETTINGS || //
			(player == null) || //
			(_uiKeyMapping == null) || //
			(getClient().getConnectionState() != ConnectionState.IN_GAME))
		{
			return;
		}
		
		String uiKeyMapping = "";
		for (Byte b : _uiKeyMapping)
		{
			uiKeyMapping += b + SPLIT_VAR;
		}
		player.getVariables().set(PlayerVariables.UI_KEY_MAPPING, uiKeyMapping);
	}
}
