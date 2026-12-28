package ai.others;

import org.syphercore.Config;
import org.syphercore.gameserver.geoengine.GeoEngine;
import org.syphercore.gameserver.model.Location;
import org.syphercore.gameserver.model.StatSet;
import org.syphercore.gameserver.model.actor.Npc;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.util.Util;

import ai.AbstractNpcAI;

public class RandomWalkingGuards extends AbstractNpcAI
{
	private static final int[] GUARDS =
	{
		31032, // talking island
		31033, // elf village
		31034, // dark elf village
		31036, // orc village
		31035, // dwarf village
	};
	// Others
	private static final int MIN_WALK_DELAY = 15000;
	private static final int MAX_WALK_DELAY = 45000;
	
	private RandomWalkingGuards()
	{
		addSpawnId(GUARDS);
	}
	
	@Override
	public void onTimerEvent(String event, StatSet params, Npc npc, Player player)
	{
		if ((npc != null) && !npc.isDead() && npc.isSpawned())
		{
			if (!npc.isInCombat())
			{
				final Location randomLoc = Util.getRandomPosition(npc.getSpawn().getLocation(), 0, Config.MAX_DRIFT_RANGE);
				addMoveToDesire(npc, GeoEngine.getInstance().getValidLocation(npc.getX(), npc.getY(), npc.getZ(), randomLoc.getX(), randomLoc.getY(), randomLoc.getZ(), npc.getInstanceWorld()), 23);
			}
			getTimers().addTimer("RANDOM_WALK_" + npc.getObjectId(), null, getRandom(MIN_WALK_DELAY, MAX_WALK_DELAY), npc, null);
		}
	}
	
	@Override
	public String onSpawn(Npc npc)
	{
		getTimers().addTimer("RANDOM_WALK_" + npc.getObjectId(), null, getRandom(MIN_WALK_DELAY, MAX_WALK_DELAY), npc, null);
		return super.onSpawn(npc);
	}
	
	public static void main(String[] args)
	{
		new RandomWalkingGuards();
	}
}
