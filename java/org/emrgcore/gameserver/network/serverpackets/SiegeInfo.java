package org.emrgcore.gameserver.network.serverpackets;

import java.util.Calendar;

import org.emrgcore.commons.network.WritableBuffer;
import org.emrgcore.Config;
import org.emrgcore.gameserver.data.sql.ClanTable;
import org.emrgcore.gameserver.model.actor.Player;
import org.emrgcore.gameserver.model.clan.Clan;
import org.emrgcore.gameserver.model.siege.Castle;
import org.emrgcore.gameserver.network.GameClient;
import org.emrgcore.gameserver.network.PacketLogger;
import org.emrgcore.gameserver.network.ServerPackets;

/**
 * Shows the Siege Info<br>
 * <br>
 * c = c9<br>
 * d = CastleID<br>
 * d = Show Owner Controls (0x00 default || >=0x02(mask?) owner)<br>
 * d = Owner ClanID<br>
 * S = Owner ClanName<br>
 * S = Owner Clan LeaderName<br>
 * d = Owner AllyID<br>
 * S = Owner AllyName<br>
 * d = current time (seconds)<br>
 * d = Siege time (seconds) (0 for selectable)<br>
 * d = (UNKNOW) Siege Time Select Related?
 */
public class SiegeInfo extends ServerPacket
{
	private final Castle _castle;
	private final Player _player;
	
	public SiegeInfo(Castle castle, Player player)
	{
		_castle = castle;
		_player = player;
	}
	
	@Override
	public void writeImpl(GameClient client, WritableBuffer buffer)
	{
		ServerPackets.CASTLE_SIEGE_INFO.writeId(this, buffer);
		if (_castle != null)
		{
			buffer.writeInt(_castle.getResidenceId());
			final int ownerId = _castle.getOwnerId();
			buffer.writeInt((ownerId == _player.getClanId()) && (_player.isClanLeader()));
			buffer.writeInt(ownerId);
			if (ownerId > 0)
			{
				final Clan owner = ClanTable.getInstance().getClan(ownerId);
				if (owner != null)
				{
					buffer.writeString(owner.getName()); // Clan Name
					buffer.writeString(owner.getLeaderName()); // Clan Leader Name
					buffer.writeInt(owner.getAllyId()); // Ally ID
					buffer.writeString(owner.getAllyName()); // Ally Name
				}
				else
				{
					PacketLogger.warning("Null owner for castle: " + _castle.getName());
				}
			}
			else
			{
				buffer.writeString(""); // Clan Name
				buffer.writeString(""); // Clan Leader Name
				buffer.writeInt(0); // Ally ID
				buffer.writeString(""); // Ally Name
			}
			buffer.writeInt((int) (System.currentTimeMillis() / 1000));
			if (!_castle.isTimeRegistrationOver() && _player.isClanLeader() && (_player.getClanId() == _castle.getOwnerId()))
			{
				final Calendar cal = Calendar.getInstance();
				cal.setTimeInMillis(_castle.getSiegeDate().getTimeInMillis());
				cal.set(Calendar.MINUTE, 0);
				cal.set(Calendar.SECOND, 0);
				buffer.writeInt(0);
				buffer.writeInt(Config.SIEGE_HOUR_LIST.size());
				for (int hour : Config.SIEGE_HOUR_LIST)
				{
					cal.set(Calendar.HOUR_OF_DAY, hour);
					buffer.writeInt((int) (cal.getTimeInMillis() / 1000));
				}
			}
			else
			{
				buffer.writeInt((int) (_castle.getSiegeDate().getTimeInMillis() / 1000));
				buffer.writeInt(0);
			}
		}
	}
}
