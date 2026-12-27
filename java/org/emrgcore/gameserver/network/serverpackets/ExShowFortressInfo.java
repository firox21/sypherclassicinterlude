package org.emrgcore.gameserver.network.serverpackets;

import java.util.Collection;

import org.emrgcore.commons.network.WritableBuffer;
import org.emrgcore.gameserver.instancemanager.FortManager;
import org.emrgcore.gameserver.model.clan.Clan;
import org.emrgcore.gameserver.model.siege.Fort;
import org.emrgcore.gameserver.network.GameClient;
import org.emrgcore.gameserver.network.ServerPackets;

public class ExShowFortressInfo extends ServerPacket
{
	public static final ExShowFortressInfo STATIC_PACKET = new ExShowFortressInfo();
	
	private ExShowFortressInfo()
	{
	}
	
	@Override
	public void writeImpl(GameClient client, WritableBuffer buffer)
	{
		ServerPackets.EX_SHOW_FORTRESS_INFO.writeId(this, buffer);
		final Collection<Fort> forts = FortManager.getInstance().getForts();
		buffer.writeInt(forts.size());
		for (Fort fort : forts)
		{
			final Clan clan = fort.getOwnerClan();
			buffer.writeInt(fort.getResidenceId());
			buffer.writeString(clan != null ? clan.getName() : "");
			buffer.writeInt(fort.getSiege().isInProgress());
			// Time of possession
			buffer.writeInt(fort.getOwnedTime());
		}
	}
}
