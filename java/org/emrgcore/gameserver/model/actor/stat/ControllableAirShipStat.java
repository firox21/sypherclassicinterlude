package org.emrgcore.gameserver.model.actor.stat;

import org.emrgcore.gameserver.model.actor.instance.ControllableAirShip;

public class ControllableAirShipStat extends VehicleStat
{
	public ControllableAirShipStat(ControllableAirShip activeChar)
	{
		super(activeChar);
	}
	
	@Override
	public ControllableAirShip getActiveChar()
	{
		return (ControllableAirShip) super.getActiveChar();
	}
	
	@Override
	public double getMoveSpeed()
	{
		if (getActiveChar().isInDock() || (getActiveChar().getFuel() > 0))
		{
			return super.getMoveSpeed();
		}
		return super.getMoveSpeed() * 0.05f;
	}
}