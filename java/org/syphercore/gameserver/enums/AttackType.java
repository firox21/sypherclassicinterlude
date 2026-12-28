package org.syphercore.gameserver.enums;

public enum AttackType
{
	MISSED(1),
	BLOCKED(2),
	CRITICAL(4),
	SHOT_USED(8);
	
	private final int _mask;
	
	private AttackType(int mask)
	{
		_mask = mask;
	}
	
	public int getMask()
	{
		return _mask;
	}
}
