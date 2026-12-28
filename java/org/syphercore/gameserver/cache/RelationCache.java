package org.syphercore.gameserver.cache;

public class RelationCache
{
	private final int _relation;
	private final boolean _isAutoAttackable;
	
	public RelationCache(int relation, boolean isAutoAttackable)
	{
		_relation = relation;
		_isAutoAttackable = isAutoAttackable;
	}
	
	public int getRelation()
	{
		return _relation;
	}
	
	public boolean isAutoAttackable()
	{
		return _isAutoAttackable;
	}
}