package ai.others.Mammons.PriestOfMammon;

import org.syphercore.Config;
import org.syphercore.gameserver.model.Location;
import org.syphercore.gameserver.model.actor.Npc;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.util.Broadcast;

import ai.AbstractNpcAI;

public class PriestOfMammon extends AbstractNpcAI
{
	// NPC
	private static final int PRIEST = 33511;
	// Locations
	private static final Location[] LOCATIONS =
	{
		new Location(146882, 29665, -2264, 0), // Aden
		new Location(81284, 150155, -3528, 891), // Giran
		new Location(42784, -41236, -2192, 37972), // Rune
	};
	// Misc
	private static final int TELEPORT_DELAY = 1800000; // 30 minutes
	private static Npc _lastSpawn;
	
	private PriestOfMammon()
	{
		addFirstTalkId(PRIEST);
		onEvent("RESPAWN_PRIEST", null, null);
		startQuestTimer("RESPAWN_PRIEST", TELEPORT_DELAY, null, null, true);
	}
	
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		String htmltext = null;
		switch (event)
		{
			case "31113.html":
			case "31113-01.html":
			case "31113-02.html":
			{
				htmltext = event;
				break;
			}
			case "RESPAWN_PRIEST":
			{
				if (_lastSpawn != null)
				{
					_lastSpawn.deleteMe();
				}
				_lastSpawn = addSpawn(PRIEST, getRandomEntry(LOCATIONS), false, TELEPORT_DELAY);
				if (Config.ANNOUNCE_MAMMON_SPAWN)
				{
					Broadcast.toAllOnlinePlayers("Priest of Mammon has been spawned in Town of " + _lastSpawn.getCastle().getName() + ".", false);
				}
				break;
			}
		}
		return htmltext;
	}
	
	public static void main(String[] args)
	{
		new PriestOfMammon();
	}
}
