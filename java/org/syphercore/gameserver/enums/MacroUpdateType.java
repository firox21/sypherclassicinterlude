package org.syphercore.gameserver.enums;

public enum MacroUpdateType
{
	ADD(1),
	LIST(1),
	MODIFY(2),
	DELETE(0);
	
	private final int _id;
	
	private MacroUpdateType(int id)
	{
		_id = id;
	}
	
	public int getId()
	{
		return _id;
	}
}
