package org.syphercore.gameserver.model.holders;

import org.syphercore.gameserver.enums.AbsorbCrystalType;

public final class LevelingSoulCrystalInfo
{
	private final AbsorbCrystalType _absorbCrystalType;
	private final boolean _isSkillNeeded;
	private final int _chance;
	
	public LevelingSoulCrystalInfo(AbsorbCrystalType absorbCrystalType, boolean isSkillNeeded, int chance)
	{
		_absorbCrystalType = absorbCrystalType;
		_isSkillNeeded = isSkillNeeded;
		_chance = chance;
	}
	
	public AbsorbCrystalType getAbsorbCrystalType()
	{
		return _absorbCrystalType;
	}
	
	public int getChance()
	{
		return _chance;
	}
	
	public boolean isSkillNeeded()
	{
		return _isSkillNeeded;
	}
}