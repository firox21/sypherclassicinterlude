package org.syphercore.gameserver.network.clientpackets;

import org.syphercore.commons.threads.ThreadPool;
import org.syphercore.gameserver.data.xml.DoorData;
import org.syphercore.gameserver.geoengine.GeoEngine;
import org.syphercore.gameserver.model.Location;
import org.syphercore.gameserver.model.World;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.zone.ZoneId;
import org.syphercore.gameserver.network.serverpackets.ValidateLocation;

public class ValidatePosition extends ClientPacket
{
	private int _x;
	private int _y;
	private int _z;
	private int _heading;
	
	@Override
	protected void readImpl()
	{
		_x = readInt();
		_y = readInt();
		_z = readInt();
		_heading = readInt();
		readInt(); // vehicle id
	}
	
	@Override
	protected void runImpl()
	{
		final Player player = getPlayer();
		if ((player == null) || player.isTeleporting() || player.inObserverMode() || player.isCastingNow())
		{
			return;
		}
		
		final int realX = player.getX();
		final int realY = player.getY();
		int realZ = player.getZ();
		if ((_x == 0) && (_y == 0) && (realX != 0))
		{
			return;
		}
		
		if (player.isInVehicle())
		{
			return;
		}
		
		if (player.isFalling(_z))
		{
			return; // Disable validations during fall to avoid "jumping".
		}
		
		// Don't allow flying transformations outside gracia area!
		if (player.isFlyingMounted() && (_x > World.GRACIA_MAX_X))
		{
			player.untransform();
		}
		
		final int dx = _x - realX;
		final int dy = _y - realY;
		final int dz = _z - realZ;
		final double diffSq = ((dx * dx) + (dy * dy));
		// bloque
		double speedsq = player.getStat().getMoveSpeed() * player.getStat().getMoveSpeed();
		if ((diffSq <= (speedsq * 1.5)) && (dz < 1500))
		{
			player.setLastServerPosition(realX, realY, realZ);
		}
		if ((_z < -15999) || (_z > 20000))
		{
			_z = GeoEngine.getInstance().getHeight(_x, _y, realZ);
			player.teleToLocation(new Location(_x, _y, _z));
		}
		// fin bloque
		if (player.isFlying() || player.isInsideZone(ZoneId.WATER))
		{
			player.setXYZ(realX, realY, _z);
			if (diffSq > 90000)
			{
				player.sendPacket(new ValidateLocation(player));
			}
		}
		else if (diffSq < 360000) // If too large, messes observation.
		{
			if ((diffSq > 250000) || (Math.abs(dz) > 200))
			{
				if ((Math.abs(dz) > 200) && (Math.abs(dz) < 1500) && (Math.abs(_z - player.getClientZ()) < 800))
				{
					player.setXYZ(realX, realY, _z);
					realZ = _z;
				}
				else
				{
					player.sendPacket(new ValidateLocation(player));
				}
			}
		}
		
		double tolerance = player.getStat().getMoveSpeed() * 1.2;
		
		if ((player.calculateDistance3D(_x, _y, _z) > tolerance) && !player.isAttackingNow())
		{
			
			if (player.isBlinkActive() && !player.isInCombat())
			{
				ThreadPool.schedule(() -> player.setBlinkActive(false), 100);
			}
			else
			{
				
				player.setXYZ(_x, _y, player.getZ() > _z ? GeoEngine.getInstance().getHeight(_x, _y, player.getZ()) : _z);
			}
		}
		
		player.setClientX(_x);
		player.setClientY(_y);
		player.setClientZ(_z);
		player.setClientHeading(_heading); // No real need to validate heading.
		
		// SypherCore: Check for possible door logout and move over exploit. Also checked at MoveBackwardToLocation.
		if (!DoorData.getInstance().checkIfDoorsBetween(realX, realY, realZ, _x, _y, _z, player.getInstanceWorld(), false))
		{
			player.setLastServerPosition(realX, realY, realZ);
		}
	}
}
