package ai.areas.LairOfAntharas;

import org.syphercore.gameserver.model.actor.Npc;
import org.syphercore.gameserver.model.actor.Playable;
import org.syphercore.gameserver.model.actor.Player;

import ai.AbstractNpcAI;

/**
 * Pytan, Knorkiks AI.
 */
public class Pytan extends AbstractNpcAI
{
	// NPCs
	private static final int PYTAN = 20761;
	private static final int KNORIKS = 20405;
	
	private Pytan()
	{
		addKillId(PYTAN);
	}
	
	@Override
	public String onKill(Npc npc, Player killer, boolean isSummon)
	{
		if (getRandom(100) < 5)
		{
			final Npc spawnBanshee = addSpawn(KNORIKS, npc, false, 300000);
			final Playable attacker = isSummon ? killer.getServitors().values().stream().findFirst().orElse(killer.getPet()) : killer;
			addAttackPlayerDesire(spawnBanshee, attacker);
			npc.deleteMe();
		}
		return super.onKill(npc, killer, isSummon);
	}
	
	public static void main(String[] args)
	{
		new Pytan();
	}
}