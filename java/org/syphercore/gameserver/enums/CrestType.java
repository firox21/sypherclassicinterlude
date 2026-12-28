package org.syphercore.gameserver.enums;

public enum CrestType
{
	PLEDGE(1),
	PLEDGE_LARGE(2),
	ALLY(3);
	
	private final int _id;
	
	CrestType(int id)
	{
		_id = id;
	}
	
	public int getId()
	{
		return _id;
	}
	
	public static CrestType getById(int id)
	{
		for (CrestType crestType : values())
		{
			if (crestType.getId() == id)
			{
				return crestType;
			}
		}
		return null;
	}
}