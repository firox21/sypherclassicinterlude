package ai.areas.DwarvenVillage.Toma;

import org.syphercore.gameserver.model.Location;
import org.syphercore.gameserver.model.actor.Npc;
import org.syphercore.gameserver.model.actor.Player;

import ai.AbstractNpcAI;

public class Toma extends AbstractNpcAI
{
	// NPC
	private static final int TOMA = 30556;
	// Locations
	private static final Location[] LOCATIONS =
	{
		new Location(151680, -174891, -1782),
		new Location(154153, -220105, -3402),
		new Location(178834, -184336, -355, 41400)
	};
	// Misc
	private static final int TELEPORT_DELAY = 1800000; // 30 minutes
	private static Npc _toma;
	
	private Toma()
	{
		addFirstTalkId(TOMA);
		onEvent("RESPAWN_TOMA", null, null);
		startQuestTimer("RESPAWN_TOMA", TELEPORT_DELAY, null, null, true);
	}
	
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		if (event.equals("RESPAWN_TOMA"))
		{
			if (_toma != null)
			{
				_toma.deleteMe();
			}
			_toma = addSpawn(TOMA, getRandomEntry(LOCATIONS), false, TELEPORT_DELAY);
		}
		return null;
	}
	
	@Override
	public String onFirstTalk(Npc npc, Player player)
	{
		return "30556.htm";
	}
	
	public static void main(String[] args)
	{
		new Toma();
	}
}
