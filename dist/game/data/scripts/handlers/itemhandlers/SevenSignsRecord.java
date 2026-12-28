package handlers.itemhandlers;

import org.syphercore.gameserver.handler.IItemHandler;
import org.syphercore.gameserver.model.actor.Playable;
import org.syphercore.gameserver.model.item.instance.Item;
import org.syphercore.gameserver.network.SystemMessageId;
import org.syphercore.gameserver.network.serverpackets.SSQStatus;

/**
 * Item Handler for Seven Signs Record
 */
public class SevenSignsRecord implements IItemHandler
{
	@Override
	public boolean useItem(Playable playable, Item item, boolean forceUse)
	{
		if (!playable.isPlayer())
		{
			playable.sendPacket(SystemMessageId.YOUR_PET_CANNOT_CARRY_THIS_ITEM);
			return false;
		}
		
		playable.sendPacket(new SSQStatus(playable.getObjectId(), 1));
		return true;
	}
}