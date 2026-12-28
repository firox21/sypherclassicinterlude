package org.syphercore.gameserver.model.siege;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import org.syphercore.gameserver.enums.SiegeClanType;
import org.syphercore.gameserver.model.actor.Npc;

public class SiegeClan
{
	private int _clanId = 0;
	private final Set<Npc> _flag = ConcurrentHashMap.newKeySet();
	private SiegeClanType _type;
	
	public SiegeClan(int clanId, SiegeClanType type)
	{
		_clanId = clanId;
		_type = type;
	}
	
	public int getNumFlags()
	{
		return _flag.size();
	}
	
	public void addFlag(Npc flag)
	{
		_flag.add(flag);
	}
	
	public boolean removeFlag(Npc flag)
	{
		final boolean ret = _flag.remove(flag);
		flag.deleteMe();
		return ret;
	}
	
	public void removeFlags()
	{
		_flag.forEach(Npc::decayMe);
		_flag.clear();
	}
	
	public int getClanId()
	{
		return _clanId;
	}
	
	public Set<Npc> getFlag()
	{
		return _flag;
	}
	
	public SiegeClanType getType()
	{
		return _type;
	}
	
	public void setType(SiegeClanType setType)
	{
		_type = setType;
	}
}
