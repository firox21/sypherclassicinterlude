package handlers.itemhandlers;

import org.syphercore.gameserver.model.actor.Playable;
import org.syphercore.gameserver.model.item.instance.Item;
import org.syphercore.gameserver.network.SystemMessageId;

public class Elixir extends ItemSkills
{
	@Override
	public boolean useItem(Playable playable, Item item, boolean forceUse)
	{
		if (!playable.isPlayer())
		{
			playable.sendPacket(SystemMessageId.YOUR_PET_CANNOT_CARRY_THIS_ITEM);
			return false;
		}
		return super.useItem(playable, item, forceUse);
	}
}
