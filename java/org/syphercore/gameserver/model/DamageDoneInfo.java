package org.syphercore.gameserver.model;

import org.syphercore.gameserver.model.actor.Player;

public class DamageDoneInfo
{
	private final Player _attacker;
	private long _damage = 0;
	
	public DamageDoneInfo(Player attacker)
	{
		_attacker = attacker;
	}
	
	public Player getAttacker()
	{
		return _attacker;
	}
	
	public void addDamage(long damage)
	{
		_damage += damage;
	}
	
	public long getDamage()
	{
		return _damage;
	}
	
	@Override
	public boolean equals(Object obj)
	{
		return (this == obj) || ((obj instanceof DamageDoneInfo) && (((DamageDoneInfo) obj).getAttacker() == _attacker));
	}
	
	@Override
	public int hashCode()
	{
		return _attacker.getObjectId();
	}
}
