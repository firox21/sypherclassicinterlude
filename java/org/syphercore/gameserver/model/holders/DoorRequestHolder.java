package org.syphercore.gameserver.model.holders;

import org.syphercore.gameserver.model.actor.instance.Door;

public class DoorRequestHolder
{
	private final Door _target;
	
	public DoorRequestHolder(Door door)
	{
		_target = door;
	}
	
	public Door getDoor()
	{
		return _target;
	}
}
