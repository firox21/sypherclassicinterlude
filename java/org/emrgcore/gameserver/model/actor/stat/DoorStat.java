package org.emrgcore.gameserver.model.actor.stat;

import org.emrgcore.gameserver.model.actor.instance.Door;

public class DoorStat extends CreatureStat
{
	private int _upgradeHpRatio = 1;
	
	public DoorStat(Door activeChar)
	{
		super(activeChar);
	}
	
	@Override
	public Door getActiveChar()
	{
		return super.getActiveChar().asDoor();
	}
	
	@Override
	public int getMaxHp()
	{
		return super.getMaxHp() * _upgradeHpRatio;
	}
	
	public void setUpgradeHpRatio(int ratio)
	{
		_upgradeHpRatio = ratio;
	}
	
	public int getUpgradeHpRatio()
	{
		return _upgradeHpRatio;
	}
}
