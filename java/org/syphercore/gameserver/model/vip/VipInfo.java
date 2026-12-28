package org.syphercore.gameserver.model.vip;

public class VipInfo
{
	private final byte _tier;
	private final long _pointsRequired;
	private final long _pointsDepreciated;
	private float _silverCoinChance;
	private float _goldCoinChance;
	private int _skill;
	
	public VipInfo(byte tier, long pointsRequired, long pointsDepreciated)
	{
		_tier = tier;
		_pointsRequired = pointsRequired;
		_pointsDepreciated = pointsDepreciated;
	}
	
	public byte getTier()
	{
		return _tier;
	}
	
	public long getPointsRequired()
	{
		return _pointsRequired;
	}
	
	public long getPointsDepreciated()
	{
		return _pointsDepreciated;
	}
	
	public int getSkill()
	{
		return _skill;
	}
	
	public void setSkill(int skill)
	{
		_skill = skill;
	}
	
	public void setSilverCoinChance(float silverCoinChance)
	{
		_silverCoinChance = silverCoinChance;
	}
	
	public float getSilverCoinChance()
	{
		return _silverCoinChance;
	}
	
	public void setGoldCoinChance(float goldCoinChance)
	{
		_goldCoinChance = goldCoinChance;
	}
	
	public float getGoldCoinChance()
	{
		return _goldCoinChance;
	}
}
