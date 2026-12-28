package handlers.itemhandlers;

import org.syphercore.gameserver.handler.IItemHandler;
import org.syphercore.gameserver.model.actor.Playable;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.item.instance.Item;
import org.syphercore.gameserver.network.SystemMessageId;
import org.syphercore.gameserver.network.serverpackets.EtcStatusUpdate;
import org.syphercore.gameserver.network.serverpackets.SystemMessage;

/**
 * Charm Of Courage Handler
 */
public class CharmOfCourage implements IItemHandler
{
	@Override
	public boolean useItem(Playable playable, Item item, boolean forceUse)
	{
		if (!playable.isPlayer())
		{
			return false;
		}
		
		final Player player = playable.asPlayer();
		int level = player.getLevel();
		final int itemLevel = item.getTemplate().getCrystalType().getLevel();
		if (level < 20)
		{
			level = 0;
		}
		else if (level < 40)
		{
			level = 1;
		}
		else if (level < 52)
		{
			level = 2;
		}
		else if (level < 61)
		{
			level = 3;
		}
		else if (level < 76)
		{
			level = 4;
		}
		else
		{
			level = 5;
		}
		
		if (itemLevel < level)
		{
			final SystemMessage sm = new SystemMessage(SystemMessageId.S1_CANNOT_BE_USED_DUE_TO_UNSUITABLE_TERMS);
			sm.addItemName(item.getId());
			player.sendPacket(sm);
			return false;
		}
		
		if (player.destroyItemWithoutTrace("Consume", item.getObjectId(), 1, null, false))
		{
			player.setCharmOfCourage(true);
			player.sendPacket(new EtcStatusUpdate(player));
			return true;
		}
		return false;
	}
}
