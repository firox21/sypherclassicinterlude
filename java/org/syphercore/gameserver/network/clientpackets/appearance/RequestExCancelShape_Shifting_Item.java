package org.syphercore.gameserver.network.clientpackets.appearance;

import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.actor.request.ShapeShiftingItemRequest;
import org.syphercore.gameserver.network.clientpackets.ClientPacket;
import org.syphercore.gameserver.network.serverpackets.appearance.ExShapeShiftingResult;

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
