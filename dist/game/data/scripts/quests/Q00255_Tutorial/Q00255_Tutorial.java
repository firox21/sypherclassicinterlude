package quests.Q00255_Tutorial;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Logger;

import org.syphercore.Config;
import org.syphercore.gameserver.enums.CategoryType;
import org.syphercore.gameserver.enums.HtmlActionScope;
import org.syphercore.gameserver.enums.Race;
import org.syphercore.gameserver.model.Location;
import org.syphercore.gameserver.model.World;
import org.syphercore.gameserver.model.actor.Npc;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.events.EventType;
import org.syphercore.gameserver.model.events.ListenerRegisterType;
import org.syphercore.gameserver.model.events.annotations.Id;
import org.syphercore.gameserver.model.events.annotations.RegisterEvent;
import org.syphercore.gameserver.model.events.annotations.RegisterType;
import org.syphercore.gameserver.model.events.impl.creature.player.OnPlayerBypass;
import org.syphercore.gameserver.model.events.impl.creature.player.OnPlayerItemPickup;
import org.syphercore.gameserver.model.events.impl.creature.player.OnPlayerLogin;
import org.syphercore.gameserver.model.events.impl.creature.player.OnPlayerPressTutorialMark;
import org.syphercore.gameserver.model.holders.ItemHolder;
import org.syphercore.gameserver.model.holders.QuestSoundHtmlHolder;
import org.syphercore.gameserver.model.item.instance.Item;
import org.syphercore.gameserver.model.quest.Quest;
import org.syphercore.gameserver.model.quest.QuestState;
import org.syphercore.gameserver.network.NpcStringId;
import org.syphercore.gameserver.network.serverpackets.ExShowScreenMessage;
import org.syphercore.gameserver.network.serverpackets.PlaySound;
import org.syphercore.gameserver.network.serverpackets.TutorialCloseHtml;
import org.syphercore.gameserver.network.serverpackets.TutorialShowHtml;
import org.syphercore.gameserver.network.serverpackets.TutorialShowQuestionMark;

/**
 * Tutorial Quest
 */
public class Q00255_Tutorial extends Quest
{
	private static final Logger LOGGER = Logger.getLogger(Q00255_Tutorial.class.getName());
	
	// NPCs
	private static final List<Integer> NEWBIE_HELPERS = new ArrayList<>();
	static
	{
		NEWBIE_HELPERS.add(30009); // human fighter
		NEWBIE_HELPERS.add(30019); // human mystic
		NEWBIE_HELPERS.add(30400); // elf
		NEWBIE_HELPERS.add(30131); // dark elf
		NEWBIE_HELPERS.add(30575); // orc
		NEWBIE_HELPERS.add(30530); // dwarf
	}
	private static final List<Integer> SUPERVISORS = new ArrayList<>();
	static
	{
		SUPERVISORS.add(30008); // human fighter
		SUPERVISORS.add(30017); // human mystic
		SUPERVISORS.add(30370); // elf
		SUPERVISORS.add(30129); // dark elf
		SUPERVISORS.add(30573); // orc
		SUPERVISORS.add(30528); // dwarf
	}
	// Monsters
	private static final int[] GREMLINS =
	{
		18342, // this is used for now
		20001
	};
	// Items
	private static final int BLUE_GEM = 6353;
	private static final ItemHolder SOULSHOT_REWARD = new ItemHolder(5789, 200);
	private static final ItemHolder SPIRITSHOT_REWARD = new ItemHolder(5790, 100);
	// Others
	private static final Map<Integer, QuestSoundHtmlHolder> STARTING_VOICE_HTML = new HashMap<>();
	static
	{
		STARTING_VOICE_HTML.put(0, new QuestSoundHtmlHolder("tutorial_voice_001a", "tutorial_human_fighter001.html"));
		STARTING_VOICE_HTML.put(10, new QuestSoundHtmlHolder("tutorial_voice_001b", "tutorial_human_mage001.html"));
		STARTING_VOICE_HTML.put(18, new QuestSoundHtmlHolder("tutorial_voice_001c", "tutorial_elven_fighter001.html"));
		STARTING_VOICE_HTML.put(25, new QuestSoundHtmlHolder("tutorial_voice_001d", "tutorial_elven_mage001.html"));
		STARTING_VOICE_HTML.put(31, new QuestSoundHtmlHolder("tutorial_voice_001e", "tutorial_delf_fighter001.html"));
		STARTING_VOICE_HTML.put(38, new QuestSoundHtmlHolder("tutorial_voice_001f", "tutorial_delf_mage001.html"));
		STARTING_VOICE_HTML.put(44, new QuestSoundHtmlHolder("tutorial_voice_001g", "tutorial_orc_fighter001.html"));
		STARTING_VOICE_HTML.put(49, new QuestSoundHtmlHolder("tutorial_voice_001h", "tutorial_orc_mage001.html"));
		STARTING_VOICE_HTML.put(53, new QuestSoundHtmlHolder("tutorial_voice_001i", "tutorial_dwarven_fighter001.html"));
	}
	private static final Map<Integer, Location> HELPER_LOCATION = new HashMap<>();
	static
	{
		HELPER_LOCATION.put(0, new Location(-71424, 258336, -3109));
		HELPER_LOCATION.put(10, new Location(-91036, 248044, -3568));
		HELPER_LOCATION.put(18, new Location(46112, 41200, -3504));
		HELPER_LOCATION.put(25, new Location(46112, 41200, -3504));
		HELPER_LOCATION.put(31, new Location(28384, 11056, -4233));
		HELPER_LOCATION.put(38, new Location(28384, 11056, -4233));
		HELPER_LOCATION.put(44, new Location(-56736, -113680, -672));
		HELPER_LOCATION.put(49, new Location(-56736, -113680, -672));
		HELPER_LOCATION.put(53, new Location(108567, -173994, -406));
	}
	private static final Map<Integer, Location> COMPLETE_LOCATION = new HashMap<>();
	static
	{
		COMPLETE_LOCATION.put(0, new Location(-84081, 243227, -3723));
		COMPLETE_LOCATION.put(10, new Location(-84081, 243227, -3723));
		COMPLETE_LOCATION.put(18, new Location(45475, 48359, -3060));
		COMPLETE_LOCATION.put(25, new Location(45475, 48359, -3060));
		COMPLETE_LOCATION.put(31, new Location(12111, 16686, -4582));
		COMPLETE_LOCATION.put(38, new Location(12111, 16686, -4582));
		COMPLETE_LOCATION.put(44, new Location(-45032, -113598, -192));
		COMPLETE_LOCATION.put(49, new Location(-45032, -113598, -192));
		COMPLETE_LOCATION.put(53, new Location(115632, -177996, -905));
	}
	private static final String TUTORIAL_BYPASS = "Quest Q00255_Tutorial ";
	private static final int QUESTION_MARK_ID_1 = 1;
	private static final int QUESTION_MARK_ID_2 = 5;
	private static final int QUESTION_MARK_ID_3 = 28;
	
	public Q00255_Tutorial()
	{
		super(255);
		addTalkId(NEWBIE_HELPERS);
		addTalkId(SUPERVISORS);
		addFirstTalkId(NEWBIE_HELPERS);
		addFirstTalkId(SUPERVISORS);
		addKillId(GREMLINS);
		registerQuestItems(BLUE_GEM);
	}
	
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, false);
		if (qs == null)
		{
			return null;
		}
		
		String htmltext = null;
		switch (event)
		{
			case "start_newbie_tutorial":
			{
				if (qs.getMemoState() < 4)
				{
					qs.startQuest();
					qs.setMemoState(1);
					playTutorialVoice(player, STARTING_VOICE_HTML.get(player.getClassId().getId()).getSound());
					showTutorialHtml(player, STARTING_VOICE_HTML.get(player.getClassId().getId()).getHtml());
				}
				break;
			}
			case "tutorial_02.html":
			case "tutorial_03.html":
			{
				if (qs.isMemoState(1))
				{
					showTutorialHtml(player, event);
				}
				break;
			}
			case "question_mark_1":
			{
				if (qs.isMemoState(1) && hasTutorialLocation(HELPER_LOCATION, player))
				{
					player.sendPacket(new TutorialShowQuestionMark(QUESTION_MARK_ID_1, 0));
					player.sendPacket(TutorialCloseHtml.STATIC_PACKET);
					player.clearHtmlActions(HtmlActionScope.TUTORIAL_HTML);
				}
				break;
			}
			case "reward_2":
			{
				if (qs.isMemoState(4))
				{
					qs.setMemoState(5);
					if (player.isMageClass() && (player.getRace() != Race.ORC))
					{
						giveItems(player, SPIRITSHOT_REWARD);
						playTutorialVoice(player, "tutorial_voice_027");
					}
					else
					{
						giveItems(player, SOULSHOT_REWARD);
						playTutorialVoice(player, "tutorial_voice_026");
					}
					htmltext = (npc != null ? npc.getId() : player.getTarget().getId()) + "-3.html";
					if (hasTutorialLocation(COMPLETE_LOCATION, player) && !player.isInCategory(CategoryType.THIRD_CLASS_GROUP) && (player.getClassId().level() < 3))
					{
						player.sendPacket(new TutorialShowQuestionMark(QUESTION_MARK_ID_3, 0));
					}
				}
				break;
			}
			case "close_tutorial":
			{
				player.sendPacket(TutorialCloseHtml.STATIC_PACKET);
				player.clearHtmlActions(HtmlActionScope.TUTORIAL_HTML);
				break;
			}
		}
		return htmltext;
	}
	
	@Override
	public String onFirstTalk(Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, false);
		if (qs != null)
		{
			// start newbie helpers
			if (NEWBIE_HELPERS.contains(npc.getId()))
			{
				if (hasQuestItems(player, BLUE_GEM))
				{
					qs.setMemoState(3);
				}
				switch (qs.getMemoState())
				{
					case 0:
					case 1:
					{
						player.sendPacket(TutorialCloseHtml.STATIC_PACKET);
						player.clearHtmlActions(HtmlActionScope.TUTORIAL_HTML);
						qs.setMemoState(2);
						if (!player.isMageClass())
						{
							return "tutorial_05_fighter.html";
						}
						else if (player.getRace() == Race.ORC)
						{
							return "tutorial_05_mystic_orc.html";
						}
						return "tutorial_05_mystic.html";
					}
					case 2:
					{
						if (!player.isMageClass())
						{
							return "tutorial_05_fighter_back.html";
						}
						else if (player.getRace() == Race.ORC)
						{
							return "tutorial_05_mystic_orc_back.html";
						}
						return "tutorial_05_mystic_back.html";
					}
					case 3:
					{
						player.sendPacket(TutorialCloseHtml.STATIC_PACKET);
						player.clearHtmlActions(HtmlActionScope.TUTORIAL_HTML);
						qs.setMemoState(4);
						takeItems(player, BLUE_GEM, -1);
						if (player.isMageClass() && (player.getRace() != Race.ORC))
						{
							giveItems(player, SPIRITSHOT_REWARD);
							playTutorialVoice(player, "tutorial_voice_027");
							return npc.getId() + "-3.html";
						}
						giveItems(player, SOULSHOT_REWARD);
						playTutorialVoice(player, "tutorial_voice_026");
						return npc.getId() + "-2.html";
					}
					case 4:
					{
						return npc.getId() + "-4.html";
					}
					case 5:
					case 6:
					{
						return npc.getId() + "-5.html";
					}
				}
			}
			// else supervisors
			switch (qs.getMemoState())
			{
				case 0:
				case 1:
				case 2:
				case 3:
				{
					return npc.getId() + "-1.html";
				}
				case 4:
				{
					return npc.getId() + "-2.html";
				}
				case 5:
				case 6:
				{
					return npc.getId() + "-4.html";
				}
			}
		}
		return npc.getId() + "-1.html";
	}
	
	@Override
	public String onKill(Npc npc, Player killer, boolean isSummon)
	{
		final QuestState qs = getQuestState(killer, false);
		if ((qs != null) && qs.isMemoState(2) && !hasQuestItems(killer, BLUE_GEM) && (getRandom(100) < 30))
		{
			// check for too many gems on ground
			int counter = 0;
			for (Item item : World.getInstance().getVisibleObjectsInRange(killer, Item.class, 1500))
			{
				if (item.getId() == BLUE_GEM)
				{
					counter++;
				}
			}
			if (counter < 10) // do not drop if more than 10
			{
				npc.dropItem(killer, BLUE_GEM, 1);
			}
		}
		return super.onKill(npc, killer, isSummon);
	}
	
	@RegisterEvent(EventType.ON_PLAYER_ITEM_PICKUP)
	@RegisterType(ListenerRegisterType.ITEM)
	@Id(BLUE_GEM)
	public void onPlayerItemPickup(OnPlayerItemPickup event)
	{
		final Player player = event.getPlayer();
		final QuestState qs = getQuestState(player, false);
		if ((qs != null) && (qs.getMemoState() < 3) && hasTutorialLocation(HELPER_LOCATION, player))
		{
			qs.setMemoState(3);
			playSound(player, "ItemSound.quest_tutorial");
			playTutorialVoice(player, "tutorial_voice_013");
			player.sendPacket(new TutorialShowQuestionMark(QUESTION_MARK_ID_2, 0));
		}
	}
	
	@RegisterEvent(EventType.ON_PLAYER_PRESS_TUTORIAL_MARK)
	@RegisterType(ListenerRegisterType.GLOBAL_PLAYERS)
	public void onPlayerPressTutorialMark(OnPlayerPressTutorialMark event)
	{
		final QuestState qs = getQuestState(event.getPlayer(), false);
		if (qs == null)
		{
			return;
		}
		
		final Player player = event.getPlayer();
		switch (event.getMarkId())
		{
			case QUESTION_MARK_ID_1:
			{
				if (qs.isMemoState(1))
				{
					final Location location = resolveTutorialLocation(HELPER_LOCATION, player);
					if (location == null)
					{
						closeTutorialMarkSafely(player, event, "HELPER_LOCATION");
						break;
					}
					showOnScreenMsg(player, NpcStringId.SPEAK_WITH_THE_NEWBIE_HELPER, ExShowScreenMessage.TOP_CENTER, 5000);
					addRadar(player, location.getX(), location.getY(), location.getZ());
					showTutorialHtml(player, "tutorial_04.html");
				}
				break;
			}
			case QUESTION_MARK_ID_2:
			{
				if (qs.isMemoState(3))
				{
					final Location location = resolveTutorialLocation(HELPER_LOCATION, player);
					if (location == null)
					{
						closeTutorialMarkSafely(player, event, "HELPER_LOCATION");
						break;
					}
					addRadar(player, location.getX(), location.getY(), location.getZ());
					showTutorialHtml(player, "tutorial_06.html");
				}
				break;
			}
			case QUESTION_MARK_ID_3:
			{
				if (qs.isMemoState(5))
				{
					if (player.isInCategory(CategoryType.THIRD_CLASS_GROUP) || (player.getClassId().level() >= 3))
					{
						player.sendPacket(TutorialCloseHtml.STATIC_PACKET);
						break;
					}
					final Location location = resolveTutorialLocation(COMPLETE_LOCATION, player);
					if (location == null)
					{
						closeTutorialMarkSafely(player, event, "COMPLETE_LOCATION");
						break;
					}
					addRadar(player, location.getX(), location.getY(), location.getZ());
					playSound(player, "ItemSound.quest_tutorial");
				}
				break;
			}
		}
	}
	
	@RegisterEvent(EventType.ON_PLAYER_BYPASS)
	@RegisterType(ListenerRegisterType.GLOBAL_PLAYERS)
	public void onPlayerBypass(OnPlayerBypass event)
	{
		final Player player = event.getPlayer();
		if (event.getCommand().startsWith(TUTORIAL_BYPASS))
		{
			notifyEvent(event.getCommand().replace(TUTORIAL_BYPASS, ""), null, player);
		}
	}
	
	@RegisterEvent(EventType.ON_PLAYER_LOGIN)
	@RegisterType(ListenerRegisterType.GLOBAL_PLAYERS)
	public void onPlayerLogin(OnPlayerLogin event)
	{
		if (Config.DISABLE_TUTORIAL)
		{
			return;
		}
		
		final Player player = event.getPlayer();
		if (player.getLevel() > 6)
		{
			return;
		}
		
		final QuestState qs = getQuestState(player, true);
		if ((qs != null) && (qs.getMemoState() < 4) && STARTING_VOICE_HTML.containsKey(player.getClassId().getId()))
		{
			startQuestTimer("start_newbie_tutorial", 5000, null, player);
		}
	}
	
	private Location resolveTutorialLocation(Map<Integer, Location> locations, Player player)
	{
		return locations.get(player.getClassId().getRootClassId().getId());
	}
	
	private boolean hasTutorialLocation(Map<Integer, Location> locations, Player player)
	{
		return locations.containsKey(player.getClassId().getRootClassId().getId());
	}
	
	private void closeTutorialMarkSafely(Player player, OnPlayerPressTutorialMark event, String locationKey)
	{
		player.sendPacket(TutorialCloseHtml.STATIC_PACKET);
		LOGGER.warning(() -> "Q00255_Tutorial: missing tutorial location for mark " + event.getMarkId() + " (player=" + player.getName() + ", classId=" + player.getClassId().getId() + ", rootClassId=" + player.getClassId().getRootClassId().getId() + ", level=" + player.getLevel() + ", locationKey=" + locationKey + ").");
	}
	
	private void showTutorialHtml(Player player, String html)
	{
		player.sendPacket(new TutorialShowHtml(getHtm(player, html)));
	}
	
	public void playTutorialVoice(Player player, String voice)
	{
		player.sendPacket(new PlaySound(2, voice, 0, 0, player.getX(), player.getY(), player.getZ()));
	}
}
