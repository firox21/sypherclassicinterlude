package org.syphercore.gameserver.model;

import org.syphercore.gameserver.model.actor.Creature;

public class AggroInfo
{
	private static final long MAX_VALUE = 1000000000000000L;
	
	private final Creature _attacker;
	private long _hate = 0;
	private long _damage = 0;
	
	public AggroInfo(Creature pAttacker)
	{
		_attacker = pAttacker;
	}
	
	public Creature getAttacker()
	{
		return _attacker;
	}
	
	public long getHate()
	{
		return _hate;
	}
	
	public long checkHate(Creature owner)
	{
		if (_attacker.isAlikeDead() || !_attacker.isSpawned() || !owner.isInSurroundingRegion(_attacker))
		{
			_hate = 0;
		}
		return _hate;
	}
	
	public void addHate(long value)
	{
		_hate = Math.min(_hate + value, MAX_VALUE);
	}
	
	public void stopHate()
	{
		_hate = 0;
	}
	
	public long getDamage()
	{
		return _damage;
	}
	
	public void addDamage(long value)
	{
		_damage = Math.min(_damage + value, MAX_VALUE);
	}
	
	@Override
	public boolean equals(Object obj)
	{
		if (this == obj)
		{
			return true;
		}
		
		if (obj instanceof AggroInfo)
		{
			return (((AggroInfo) obj).getAttacker() == _attacker);
		}
		
		return false;
	}
	
	@Override
	public int hashCode()
	{
		return _attacker.getObjectId();
	}
	
	@Override
	public String toString()
	{
		return "AggroInfo [attacker=" + _attacker + ", hate=" + _hate + ", damage=" + _damage + "]";
	}
}
