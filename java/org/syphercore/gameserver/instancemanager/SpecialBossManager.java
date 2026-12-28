package org.syphercore.gameserver.instancemanager;

/**
 * Registry for custom special raid bosses tracked on the Community Board Special tab.
 * Spawn, respawn, and status are handled by {@link DBSpawnManager} like normal raid bosses.
 */
public class SpecialBossManager
{
	private static final int[] BOSS_IDS =
	{
		25305,
		25315,
		25319,
		25450
	};

	protected SpecialBossManager()
	{
	}

	public boolean isSpecialBoss(final int npcId)
	{
		for (final int id : BOSS_IDS)
		{
			if (id == npcId)
			{
				return true;
			}
		}
		return false;
	}

	public int[] getBossIds()
	{
		return BOSS_IDS.clone();
	}

	public static SpecialBossManager getInstance()
	{
		return SingletonHolder.INSTANCE;
	}

	private static class SingletonHolder
	{
		protected static final SpecialBossManager INSTANCE = new SpecialBossManager();
	}
}
