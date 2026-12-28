package org.syphercore.gameserver.model.skill;

public class MountEnabledSkillList
{
	private static final int STRIDER_SIEGE_ASSAULT = 325;
	private static final int WYVERN_BREATH = 4289;
	
	public static boolean contains(int skillId)
	{
		return (skillId == STRIDER_SIEGE_ASSAULT) || (skillId == WYVERN_BREATH);
	}
}
