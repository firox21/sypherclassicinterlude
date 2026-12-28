package org.syphercore.gameserver.model.actor.stat;

import org.syphercore.Config;
import org.syphercore.gameserver.model.actor.Summon;

public class SummonStat extends PlayableStat
{
	public SummonStat(Summon activeChar)
	{
		super(activeChar);
	}
	
	@Override
	public Summon getActiveChar()
	{
		return super.getActiveChar().asSummon();
	}
	
	@Override
	public double getRunSpeed()
	{
		final double val = super.getRunSpeed() + Config.RUN_SPD_BOOST;
		
		// Apply max run speed cap.
		if (val > Config.MAX_RUN_SPEED_SUMMON) // In retail maximum run speed is 350 for summons and 300 for players
		{
			return Config.MAX_RUN_SPEED_SUMMON;
		}
		return val;
	}
	
	@Override
	public double getWalkSpeed()
	{
		final double val = super.getWalkSpeed() + Config.RUN_SPD_BOOST;
		
		// Apply max run speed cap.
		if (val > Config.MAX_RUN_SPEED_SUMMON) // In retail maximum run speed is 350 for summons and 300 for players
		{
			return Config.MAX_RUN_SPEED_SUMMON;
		}
		return val;
	}
}
