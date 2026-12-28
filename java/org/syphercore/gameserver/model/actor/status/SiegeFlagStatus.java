package org.syphercore.gameserver.model.actor.status;

import org.syphercore.gameserver.model.actor.Creature;
import org.syphercore.gameserver.model.actor.instance.SiegeFlag;

public class SiegeFlagStatus extends NpcStatus
{
	public SiegeFlagStatus(SiegeFlag activeChar)
	{
		super(activeChar);
	}
	
	@Override
	public void reduceHp(double value, Creature attacker)
	{
		reduceHp(value, attacker, true, false, false);
	}
	
	@Override
	public void reduceHp(double value, Creature attacker, boolean awake, boolean isDOT, boolean isHpConsumption)
	{
		if (getActiveChar().isAdvancedHeadquarter())
		{
			super.reduceHp(value / 2, attacker, awake, isDOT, isHpConsumption);
		}
		super.reduceHp(value, attacker, awake, isDOT, isHpConsumption);
	}
	
	@Override
	public SiegeFlag getActiveChar()
	{
		return (SiegeFlag) super.getActiveChar();
	}
}