package org.syphercore.gameserver.network.clientpackets;

import org.syphercore.gameserver.data.sql.CrestTable;
import org.syphercore.gameserver.model.Crest;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.network.serverpackets.ExPledgeEmblem;

public class RequestExPledgeCrestLarge extends ClientPacket
{
	private int _crestId;
	private int _clanId;
	
	@Override
	protected void readImpl()
	{
		_crestId = readInt();
		_clanId = readInt();
	}
	
	@Override
	protected void runImpl()
	{
		final Player player = getPlayer();
		if (player == null)
		{
			return;
		}
		
		final Crest crest = CrestTable.getInstance().getCrest(_crestId);
		final byte[] data = crest != null ? crest.getData() : null;
		if (data != null)
		{
			for (int i = 0; i <= 4; i++)
			{
				final int size = Math.max(Math.min(14336, data.length - (14336 * i)), 0);
				if (size == 0)
				{
					continue;
				}
				final byte[] chunk = new byte[size];
				System.arraycopy(data, (14336 * i), chunk, 0, size);
				player.sendPacket(new ExPledgeEmblem(_crestId, chunk, _clanId, i));
			}
		}
	}
}
