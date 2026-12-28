package org.syphercore.gameserver.model.actor.status;

import org.syphercore.gameserver.model.actor.Attackable;
import org.syphercore.gameserver.model.actor.Creature;

public class AttackableStatus extends NpcStatus
{
	public AttackableStatus(Attackable activeChar)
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
		final Attackable attackable = getActiveChar();
		if (attackable.isDead())
		{
			return;
		}
		
		if (value > 0)
		{
			if (attackable.isOverhit())
			{
				attackable.setOverhitValues(attacker, value);
			}
			else
			{
				attackable.overhitEnabled(false);
			}
		}
		else
		{
			attackable.overhitEnabled(false);
		}
		
		super.reduceHp(value, attacker, awake, isDOT, isHpConsumption);
		
		if (!attackable.isDead())
		{
			// And the attacker's hit didn't kill the mob, clear the over-hit flag
			attackable.overhitEnabled(false);
		}
	}
	
	@Override
	public boolean setCurrentHp(double newHp, boolean broadcastPacket)
	{
		return super.setCurrentHp(newHp, true);
	}
	
	@Override
	public Attackable getActiveChar()
	{
		return super.getActiveChar().asAttackable();
	}
}