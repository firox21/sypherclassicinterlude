package org.emrgcore.gameserver.model.actor.instance;

import java.util.logging.Logger;

import org.emrgcore.gameserver.ai.BoatAI;
import org.emrgcore.gameserver.enums.InstanceType;
import org.emrgcore.gameserver.model.Location;
import org.emrgcore.gameserver.model.actor.Player;
import org.emrgcore.gameserver.model.actor.Vehicle;
import org.emrgcore.gameserver.model.actor.templates.CreatureTemplate;
import org.emrgcore.gameserver.network.serverpackets.VehicleDeparture;
import org.emrgcore.gameserver.network.serverpackets.VehicleInfo;
import org.emrgcore.gameserver.network.serverpackets.VehicleStarted;

public class Boat extends Vehicle
{
	protected static final Logger LOGGER_BOAT = Logger.getLogger(Boat.class.getName());
	
	public Boat(CreatureTemplate template)
	{
		super(template);
		setInstanceType(InstanceType.Boat);
		setAI(new BoatAI(this));
	}
	
	@Override
	public boolean isBoat()
	{
		return true;
	}
	
	@Override
	public int getId()
	{
		return 0;
	}
	
	@Override
	public boolean moveToNextRoutePoint()
	{
		final boolean result = super.moveToNextRoutePoint();
		if (result)
		{
			broadcastPacket(new VehicleDeparture(this));
		}
		return result;
	}
	
	@Override
	public void oustPlayer(Player player)
	{
		super.oustPlayer(player);
		
		final Location loc = getOustLoc();
		if (player.isOnline())
		{
			player.teleToLocation(loc.getX(), loc.getY(), loc.getZ());
		}
		else
		{
			player.setXYZInvisible(loc.getX(), loc.getY(), loc.getZ()); // disconnects handling
		}
	}
	
	@Override
	public void stopMove(Location loc)
	{
		super.stopMove(loc);
		
		broadcastPacket(new VehicleStarted(this, 0));
		broadcastPacket(new VehicleInfo(this));
	}
	
	@Override
	public void sendInfo(Player player)
	{
		player.sendPacket(new VehicleInfo(this));
	}
}
