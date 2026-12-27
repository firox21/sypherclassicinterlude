package org.emrgcore.gameserver.network.clientpackets;

import org.emrgcore.gameserver.instancemanager.BoatManager;
import org.emrgcore.gameserver.model.Location;
import org.emrgcore.gameserver.model.actor.Player;
import org.emrgcore.gameserver.model.actor.instance.Boat;
import org.emrgcore.gameserver.model.zone.ZoneId;
import org.emrgcore.gameserver.network.serverpackets.ActionFailed;
import org.emrgcore.gameserver.network.serverpackets.GetOnVehicle;

public class RequestGetOnVehicle extends ClientPacket
{
	private int _boatId;
	private Location _pos;
	
	@Override
	protected void readImpl()
	{
		_boatId = readInt();
		_pos = new Location(readInt(), readInt(), readInt());
	}
	
	@Override
	protected void runImpl()
	{
		final Player player = getPlayer();
		if (player == null)
		{
			return;
		}
		
		Boat boat;
		if (player.isInBoat())
		{
			boat = player.getBoat();
			if (boat.getObjectId() != _boatId)
			{
				player.sendPacket(ActionFailed.STATIC_PACKET);
				return;
			}
		}
		else
		{
			boat = BoatManager.getInstance().getBoat(_boatId);
			if ((boat == null) || boat.isMoving() || !player.isInsideRadius3D(boat, 1000))
			{
				player.sendPacket(ActionFailed.STATIC_PACKET);
				return;
			}
		}
		
		player.setInVehiclePosition(_pos);
		player.setVehicle(boat);
		player.broadcastPacket(new GetOnVehicle(player.getObjectId(), boat.getObjectId(), _pos));
		player.setXYZ(boat.getX(), boat.getY(), boat.getZ());
		player.setInsideZone(ZoneId.PEACE, true);
		player.revalidateZone(true);
	}
}
