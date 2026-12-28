package ai.bosses.IceFairySirra;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import org.syphercore.Config;
import org.syphercore.gameserver.instancemanager.GlobalVariablesManager;
import org.syphercore.gameserver.model.Location;
import org.syphercore.gameserver.model.Party;
import org.syphercore.gameserver.model.actor.Npc;
import org.syphercore.gameserver.model.actor.Player;

import ai.AbstractNpcAI;

/**
 * Ice Fairy Sirra, in the castle of the Ice Queen.<br>
 * Freya's Steward lets a party in when every member brings 10 Silver Hemocytes. The gates close behind them for 30 minutes.
 */
public class IceFairySirra extends AbstractNpcAI
{
	// NPCs
	private static final int STEWARD = 32029;
	private static final int SIRRA = 29056;
	private static final int CAPTAIN = 29060;
	// Items
	private static final int SILVER_HEMOCYTE = 8057;
	private static final int HEMOCYTE_COUNT = 10;
	// Doors
	private static final int[] GATES =
	{
		23140001,
		23140002
	};
	// Locations
	private static final Location ENTRANCE = new Location(113533, -126159, -3488);
	private static final Location CAPTAIN_LOC = new Location(105546, -127892, -2768);
	private static final Location SIRRA_LOC = new Location(102779, -125920, -2840);
	private static final Location[] GUARD_LOCS =
	{
		new Location(111719, -126646, -2992),
		new Location(109509, -128946, -3216),
		new Location(109680, -125756, -3136)
	};
	private static final int[] GUARDS =
	{
		22100, // Freya's Gardener
		22102, // Freya's Servant
		22104 // Freya's Dog
	};
	// Misc
	private static final String RESPAWN_VAR = "IceFairySirraRespawn";
	private static final long FIGHT_TIME = 30 * 60000L;
	private static final long LOOT_TIME = 5 * 60000L;
	// The same respawn as the other raid bosses: 18 hours, plus or minus 30 minutes.
	private static final long RESPAWN = 18 * 3600000L;
	private static final long RESPAWN_RANDOM = 30 * 60000L;
	
	private final List<Npc> _spawns = new CopyOnWriteArrayList<>();
	private boolean _inFight = false;
	
	private IceFairySirra()
	{
		addStartNpc(STEWARD);
		addTalkId(STEWARD);
		addFirstTalkId(STEWARD);
		addKillId(SIRRA);
	}
	
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		switch (event)
		{
			case "enter":
			{
				return enter(npc, player);
			}
			case "end":
			{
				endFight();
				break;
			}
		}
		return null;
	}
	
	@Override
	public String onFirstTalk(Npc npc, Player player)
	{
		return "32029.html";
	}
	
	private synchronized String enter(Npc npc, Player player)
	{
		if ((npc == null) || (npc.getId() != STEWARD))
		{
			return null;
		}
		if (_inFight)
		{
			return "32029-busy.html";
		}
		if (GlobalVariablesManager.getInstance().getLong(RESPAWN_VAR, 0) > System.currentTimeMillis())
		{
			return "32029-dead.html";
		}
		
		final Party party = player.getParty();
		if ((party == null) || !party.isLeader(player))
		{
			return "32029-party.html";
		}
		
		final List<Player> members = party.getMembers();
		for (Player member : members)
		{
			if (member.isDead() || !member.isInsideRadius3D(npc, 1000) || (getQuestItemsCount(member, SILVER_HEMOCYTE) < HEMOCYTE_COUNT))
			{
				return "32029-items.html";
			}
		}
		
		_inFight = true;
		for (Player member : members)
		{
			takeItems(member, SILVER_HEMOCYTE, HEMOCYTE_COUNT);
			member.teleToLocation(ENTRANCE);
		}
		for (int gate : GATES)
		{
			closeDoor(gate, 0);
		}
		for (int i = 0; i < GUARDS.length; i++)
		{
			_spawns.add(addSpawn(GUARDS[i], GUARD_LOCS[i], false, 0));
		}
		_spawns.add(addSpawn(CAPTAIN, CAPTAIN_LOC, false, 0));
		_spawns.add(addSpawn(SIRRA, SIRRA_LOC, false, 0));
		startQuestTimer("end", FIGHT_TIME, null, null);
		return null;
	}
	
	@Override
	public String onKill(Npc npc, Player killer, boolean isSummon)
	{
		if (_spawns.contains(npc))
		{
			final long delay = (long) (RESPAWN * Config.RAID_MIN_RESPAWN_MULTIPLIER) + getRandom(-RESPAWN_RANDOM, RESPAWN_RANDOM);
			GlobalVariablesManager.getInstance().set(RESPAWN_VAR, System.currentTimeMillis() + delay);
			cancelQuestTimer("end", null, null);
			startQuestTimer("end", LOOT_TIME, null, null);
			for (int gate : GATES)
			{
				openDoor(gate, 0);
			}
		}
		return super.onKill(npc, killer, isSummon);
	}
	
	private synchronized void endFight()
	{
		for (Npc spawn : _spawns)
		{
			spawn.deleteMe();
		}
		_spawns.clear();
		for (int gate : GATES)
		{
			openDoor(gate, 0);
		}
		_inFight = false;
	}
	
	public static void main(String[] args)
	{
		new IceFairySirra();
	}
}
