package org.emrgcore.gameserver.network.clientpackets.appearance;

import org.emrgcore.gameserver.model.actor.Player;
import org.emrgcore.gameserver.model.actor.request.ShapeShiftingItemRequest;
import org.emrgcore.gameserver.network.clientpackets.ClientPacket;
import org.emrgcore.gameserver.network.serverpackets.appearance.ExShapeShiftingResult;

public class RequestExCancelShape_Shifting_Item extends ClientPacket
{
	@Override
	protected void readImpl()
	{
	}
	
	@Override
	protected void runImpl()
	{
		final Player player = getPlayer();
		if (player == null)
		{
			return;
		}
		
		player.removeRequest(ShapeShiftingItemRequest.class);
		player.sendPacket(ExShapeShiftingResult.FAILED);
	}
}
