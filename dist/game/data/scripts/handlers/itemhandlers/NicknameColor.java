package handlers.itemhandlers;

import org.emrgcore.gameserver.handler.IItemHandler;
import org.emrgcore.gameserver.model.actor.Playable;
import org.emrgcore.gameserver.model.item.instance.Item;
import org.emrgcore.gameserver.network.SystemMessageId;
import org.emrgcore.gameserver.network.serverpackets.ExRequestChangeNicknameColor;

public class NicknameColor implements IItemHandler
{
	@Override
	public boolean useItem(Playable playable, Item item, boolean forceUse)
	{
		if (!playable.isPlayer())
		{
			playable.sendPacket(SystemMessageId.YOUR_PET_CANNOT_CARRY_THIS_ITEM);
			return false;
		}
		
		playable.sendPacket(new ExRequestChangeNicknameColor(item.getId()));
		return true;
	}
}
