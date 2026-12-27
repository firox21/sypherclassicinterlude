package org.emrgcore.gameserver.network.serverpackets;

import java.util.Set;

import org.emrgcore.commons.network.WritableBuffer;
import org.emrgcore.gameserver.instancemanager.CursedWeaponsManager;
import org.emrgcore.gameserver.network.GameClient;
import org.emrgcore.gameserver.network.ServerPackets;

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
