package org.syphercore.gameserver.enums;

/**
 * Illegal Action Punishment Type.
 */
public enum IllegalActionPunishmentType
{
	NONE,
	BROADCAST,
	KICK,
	KICKBAN,
	JAIL;
	
	public static IllegalActionPunishmentType findByName(String name)
	{
		for (IllegalActionPunishmentType type : values())
		{
			if (type.name().equalsIgnoreCase(name))
			{
				return type;
			}
		}
		return NONE;
	}
}
