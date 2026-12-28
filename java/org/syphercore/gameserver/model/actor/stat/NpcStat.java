package org.syphercore.gameserver.model.actor.stat;

import org.syphercore.gameserver.model.actor.Npc;

public class NpcStat extends CreatureStat
{
	public NpcStat(Npc activeChar)
	{
		super(activeChar);
	}
	
	@Override
	public byte getLevel()
	{
		return getActiveChar().getTemplate().getLevel();
	}
	
	@Override
	public Npc getActiveChar()
	{
		return super.getActiveChar().asNpc();
	}
	
	@Override
	public int getPhysicalAttackAngle()
	{
		return getActiveChar().getTemplate().getBaseAttackAngle();
	}
}
