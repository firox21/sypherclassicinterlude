package org.syphercore.gameserver.network.serverpackets;

import java.util.List;

import org.syphercore.commons.network.WritableBuffer;
import org.syphercore.gameserver.instancemanager.FortSiegeManager;
import org.syphercore.gameserver.model.FortSiegeSpawn;
import org.syphercore.gameserver.model.siege.Fort;
import org.syphercore.gameserver.network.GameClient;
import org.syphercore.gameserver.network.ServerPackets;

public class ExShowFortressSiegeInfo extends ServerPacket
{
	private final int _fortId;
	private final int _size;
	private final int _csize;
	private final int _csize2;
	
	/**
	 * @param fort
	 */
	public ExShowFortressSiegeInfo(Fort fort)
	{
		_fortId = fort.getResidenceId();
		_size = fort.getFortSize();
		final List<FortSiegeSpawn> commanders = FortSiegeManager.getInstance().getCommanderSpawnList(_fortId);
		_csize = ((commanders == null) ? 0 : commanders.size());
		_csize2 = fort.getSiege().getCommanders().size();
	}
	
	@Override
	public void writeImpl(GameClient client, WritableBuffer buffer)
	{
		ServerPackets.EX_SHOW_FORTRESS_SIEGE_INFO.writeId(this, buffer);
		buffer.writeInt(_fortId); // Fortress Id
		buffer.writeInt(_size); // Total Barracks Count
		if (_csize > 0)
		{
			switch (_csize)
			{
				case 3:
				{
					switch (_csize2)
					{
						case 0:
						{
							buffer.writeInt(3);
							break;
						}
						case 1:
						{
							buffer.writeInt(2);
							break;
						}
						case 2:
						{
							buffer.writeInt(1);
							break;
						}
						case 3:
						{
							buffer.writeInt(0);
							break;
						}
					}
					break;
				}
				case 4: // TODO: change 4 to 5 once control room supported
				{
					switch (_csize2)
					{
						// TODO: once control room supported, update writeInt(0x0x) to support 5th room
						case 0:
						{
							buffer.writeInt(5);
							break;
						}
						case 1:
						{
							buffer.writeInt(4);
							break;
						}
						case 2:
						{
							buffer.writeInt(3);
							break;
						}
						case 3:
						{
							buffer.writeInt(2);
							break;
						}
						case 4:
						{
							buffer.writeInt(1);
							break;
						}
					}
					break;
				}
			}
		}
		else
		{
			for (int i = 0; i < _size; i++)
			{
				buffer.writeInt(0);
			}
		}
	}
}
