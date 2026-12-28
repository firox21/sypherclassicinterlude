package org.syphercore.gameserver.network.clientpackets;

import org.syphercore.gameserver.model.World;
import org.syphercore.gameserver.model.WorldObject;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.item.instance.Item;
import org.syphercore.gameserver.network.serverpackets.ExRpItemLink;

public class RequestExRqItemLink extends ClientPacket
{
	private int _objectId;
	
	@Override
	protected void readImpl()
	{
		_objectId = readInt();
	}
	
	@Override
	protected void runImpl()
	{
		final Player player = getPlayer();
		if (player == null)
		{
			return;
		}
		
		final WorldObject object = World.getInstance().findObject(_objectId);
		if ((object != null) && object.isItem())
		{
			final Item item = (Item) object;
			if (item.isPublished())
			{
				player.sendPacket(new ExRpItemLink(item));
			}
		}
	}
}
