package handlers.itemhandlers;

import org.emrgcore.gameserver.model.actor.Playable;
import org.emrgcore.gameserver.model.item.instance.Item;
import org.emrgcore.gameserver.network.SystemMessageId;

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
