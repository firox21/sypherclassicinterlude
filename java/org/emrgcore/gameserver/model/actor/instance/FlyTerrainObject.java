package org.emrgcore.gameserver.model.actor.instance;

import org.emrgcore.gameserver.enums.InstanceType;
import org.emrgcore.gameserver.model.actor.Npc;
import org.emrgcore.gameserver.model.actor.Player;
import org.emrgcore.gameserver.model.actor.templates.NpcTemplate;
import org.emrgcore.gameserver.network.serverpackets.ActionFailed;

public class FlyTerrainObject extends Npc
{
	public FlyTerrainObject(NpcTemplate template)
	{
		super(template);
		setInstanceType(InstanceType.FlyTerrainObject);
		setFlying(true);
	}
	
	@Override
	public void onAction(Player player, boolean interact)
	{
		player.sendPacket(ActionFailed.STATIC_PACKET);
	}
	
	@Override
	public void onActionShift(Player player)
	{
		if (player.isGM())
		{
			super.onActionShift(player);
		}
		else
		{
			player.sendPacket(ActionFailed.STATIC_PACKET);
		}
	}
}