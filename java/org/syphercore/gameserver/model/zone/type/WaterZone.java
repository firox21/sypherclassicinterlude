package org.syphercore.gameserver.model.zone.type;

import org.syphercore.gameserver.model.World;
import org.syphercore.gameserver.model.actor.Creature;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.zone.ZoneId;
import org.syphercore.gameserver.model.zone.ZoneType;
import org.syphercore.gameserver.network.serverpackets.FakePlayerInfo;
import org.syphercore.gameserver.network.serverpackets.NpcInfo;
import org.syphercore.gameserver.network.serverpackets.ServerObjectInfo;

public class WaterZone extends ZoneType
{
	public WaterZone(int id)
	{
		super(id);
	}
	
	@Override
	protected void onEnter(Creature creature)
	{
		// Tempfix for remaining in water zones on exit.
		if (!creature.isInsideZone(ZoneId.WATER))
		{
			creature.setInsideZone(ZoneId.WATER, true);
		}
		
		// TODO: update to only send speed status when that packet is known
		if (creature.isPlayer())
		{
			final Player player = creature.asPlayer();
			if (player.checkTransformed(transform -> !transform.canSwim()))
			{
				creature.stopTransformation(true);
			}
			else
			{
				player.broadcastUserInfo();
			}
		}
		else if (creature.isNpc())
		{
			World.getInstance().forEachVisibleObject(creature, Player.class, player ->
			{
				if (creature.isFakePlayer())
				{
					player.sendPacket(new FakePlayerInfo(creature.asNpc()));
				}
				else if (creature.getRunSpeed() == 0)
				{
					player.sendPacket(new ServerObjectInfo(creature.asNpc(), player));
				}
				else
				{
					player.sendPacket(new NpcInfo(creature.asNpc()));
				}
			});
		}
	}
	
	@Override
	protected void onExit(Creature creature)
	{
		// Tempfix for remaining in water zones on exit.
		if (creature.isInsideZone(ZoneId.WATER))
		{
			creature.setInsideZone(ZoneId.WATER, false);
		}
		
		// TODO: update to only send speed status when that packet is known
		if (creature.isPlayer())
		{
			// SypherCore: Attempt to stop water task.
			final Player player = creature.asPlayer();
			if (!player.isInsideZone(ZoneId.WATER))
			{
				player.stopWaterTask();
			}
			if (!player.isTeleporting())
			{
				player.broadcastUserInfo();
			}
		}
		else if (creature.isNpc())
		{
			World.getInstance().forEachVisibleObject(creature, Player.class, player ->
			{
				if (creature.isFakePlayer())
				{
					player.sendPacket(new FakePlayerInfo(creature.asNpc()));
				}
				else if (creature.getRunSpeed() == 0)
				{
					player.sendPacket(new ServerObjectInfo(creature.asNpc(), player));
				}
				else
				{
					player.sendPacket(new NpcInfo(creature.asNpc()));
				}
			});
		}
	}
	
	public int getWaterZ()
	{
		return getZone().getHighZ();
	}
}
