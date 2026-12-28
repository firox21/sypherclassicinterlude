package org.syphercore.gameserver.model.actor.stat;

import org.syphercore.gameserver.model.actor.instance.StaticObject;

public class StaticObjectStat extends CreatureStat
{
	public StaticObjectStat(StaticObject activeChar)
	{
		super(activeChar);
	}
	
	@Override
	public StaticObject getActiveChar()
	{
		return (StaticObject) super.getActiveChar();
	}
	
	@Override
	public byte getLevel()
	{
		return (byte) getActiveChar().getLevel();
	}
}
