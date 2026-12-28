package org.syphercore.gameserver.enums;

public enum FishingEndReason
{
	LOSE(0),
	WIN(1),
	STOP(2);
	
	private final int _reason;
	
	FishingEndReason(int reason)
	{
		_reason = reason;
	}
	
	public int getReason()
	{
		return _reason;
	}
}