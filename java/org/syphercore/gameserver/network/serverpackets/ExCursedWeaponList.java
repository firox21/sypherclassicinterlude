package org.syphercore.gameserver.network.serverpackets;

import java.util.Set;

import org.syphercore.commons.network.WritableBuffer;
import org.syphercore.gameserver.instancemanager.CursedWeaponsManager;
import org.syphercore.gameserver.network.GameClient;
import org.syphercore.gameserver.network.ServerPackets;

public class ExCursedWeaponList extends ServerPacket
{
	@Override
	public void writeImpl(GameClient client, WritableBuffer buffer)
	{
		ServerPackets.EX_CURSED_WEAPON_LIST.writeId(this, buffer);
		final Set<Integer> ids = CursedWeaponsManager.getInstance().getCursedWeaponsIds();
		buffer.writeInt(ids.size());
		ids.forEach(buffer::writeInt);
	}
}
