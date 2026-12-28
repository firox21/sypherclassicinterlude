package org.syphercore.gameserver.model.actor.instance;

import java.util.Iterator;
import java.util.List;

import org.syphercore.gameserver.ai.ShuttleAI;
import org.syphercore.gameserver.enums.InstanceType;
import org.syphercore.gameserver.model.Location;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.actor.Vehicle;
import org.syphercore.gameserver.model.actor.templates.CreatureTemplate;
import org.syphercore.gameserver.model.shuttle.ShuttleDataHolder;
import org.syphercore.gameserver.model.shuttle.ShuttleStop;
import org.syphercore.gameserver.network.serverpackets.shuttle.ExShuttleGetOff;
import org.syphercore.gameserver.network.serverpackets.shuttle.ExShuttleGetOn;
import org.syphercore.gameserver.network.serverpackets.shuttle.ExShuttleInfo;

public class Shuttle extends Vehicle
{
	private ShuttleDataHolder _shuttleData;
	
	public Shuttle(CreatureTemplate template)
	{
		super(template);
		setInstanceType(InstanceType.Shuttle);
		setAI(new ShuttleAI(this));
	}
	
	public List<ShuttleStop> getStops()
	{
		return _shuttleData.getStops();
	}
	
	public void closeDoor(int id)
	{
		for (ShuttleStop stop : _shuttleData.getStops())
		{
			if (stop.getId() == id)
			{
				stop.closeDoor();
				break;
			}
		}
	}
	
	public void openDoor(int id)
	{
		for (ShuttleStop stop : _shuttleData.getStops())
		{
			if (stop.getId() == id)
			{
				stop.openDoor();
				break;
			}
		}
	}
	
	@Override
	public int getId()
	{
		return _shuttleData.getId();
	}
	
	@Override
	public boolean addPassenger(Player player)
	{
		if (!super.addPassenger(player))
		{
			return false;
		}
		
		player.setVehicle(this);
		player.setInVehiclePosition(new Location(0, 0, 0));
		player.broadcastPacket(new ExShuttleGetOn(player, this));
		player.setXYZ(getX(), getY(), getZ());
		player.revalidateZone(true);
		return true;
	}
	
	public void removePassenger(Player player, int x, int y, int z)
	{
		oustPlayer(player);
		if (player.isOnline())
		{
			player.broadcastPacket(new ExShuttleGetOff(player, this, x, y, z));
			player.setXYZ(x, y, z);
			player.revalidateZone(true);
		}
		else
		{
			player.setXYZInvisible(x, y, z);
		}
	}
	
	@Override
	public void oustPlayers()
	{
		Player player;
		
		// Use iterator because oustPlayer will try to remove player from _passengers
		final Iterator<Player> iter = _passengers.iterator();
		while (iter.hasNext())
		{
			player = iter.next();
			iter.remove();
			if (player != null)
			{
				oustPlayer(player);
			}
		}
	}
	
	@Override
	public void sendInfo(Player player)
	{
		player.sendPacket(new ExShuttleInfo(this));
	}
	
	public void broadcastShuttleInfo()
	{
		broadcastPacket(new ExShuttleInfo(this));
	}
	
	public void setData(ShuttleDataHolder data)
	{
		_shuttleData = data;
	}
	
	public ShuttleDataHolder getShuttleData()
	{
		return _shuttleData;
	}
}
