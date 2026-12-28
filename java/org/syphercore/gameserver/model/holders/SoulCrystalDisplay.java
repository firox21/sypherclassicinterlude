package org.syphercore.gameserver.model.holders;

import org.syphercore.gameserver.enums.AbsorbCrystalType;

public class SoulCrystalDisplay
{
	private Integer _fromLevel = 0;
	private Integer _chance = 0;
	private Integer _npcLvl = 0;
	private final AbsorbCrystalType _absorb;
	private final String _name;
	
	public SoulCrystalDisplay(int fromLevel, int chance, AbsorbCrystalType absorb, int npcLvl, String name)
	{
		_fromLevel = fromLevel;
		_chance = chance;
		_absorb = absorb;
		_npcLvl = npcLvl;
		_name = name;
	}
	
	public Integer getFromLevel()
	{
		return _fromLevel;
	}
	
	public Integer getChance()
	{
		return _chance;
	}
	
	public AbsorbCrystalType getAbsorb()
	{
		return _absorb;
	}
	
	public Integer getLevel()
	{
		return _npcLvl;
	}
	
	public String getName()
	{
		return _name;
	}
}