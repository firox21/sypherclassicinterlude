package org.emrgcore.gameserver.network.clientpackets;

import org.emrgcore.gameserver.model.World;
import org.emrgcore.gameserver.model.WorldObject;
import org.emrgcore.gameserver.model.actor.Player;
import org.emrgcore.gameserver.model.item.instance.Item;
import org.emrgcore.gameserver.network.serverpackets.ExRpItemLink;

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
