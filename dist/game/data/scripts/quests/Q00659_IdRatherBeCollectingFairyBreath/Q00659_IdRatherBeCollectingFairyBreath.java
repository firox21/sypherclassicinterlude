package quests.Q00659_IdRatherBeCollectingFairyBreath;

import java.util.HashMap;
import java.util.Map;

import org.syphercore.gameserver.model.actor.Npc;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.quest.Quest;
import org.syphercore.gameserver.model.quest.QuestState;

/**
 * I'd Rather Be Collecting Fairy Breath (659)
 */
public class Q00659_IdRatherBeCollectingFairyBreath extends Quest
{
	// NPC
	private static final int GALATEA = 30634;
	// Item
	private static final int FAIRY_BREATH = 8286;
	// Misc
	private static final int MIN_LEVEL = 26;
	// Mobs
	private static final Map<Integer, Double> MOBS = new HashMap<>();
	static
	{
		MOBS.put(20078, 0.98); // whispering_wind
		MOBS.put(21023, 0.82); // sobing_wind
		MOBS.put(21024, 0.86); // babbleing_wind
		MOBS.put(21025, 0.90); // giggleing_wind
		MOBS.put(21026, 0.96); // singing_wind
	}
	
	public Q00659_IdRatherBeCollectingFairyBreath()
	{
		super(659);
		addStartNpc(GALATEA);
		addTalkId(GALATEA);
		addKillId(MOBS.keySet());
		registerQuestItems(FAIRY_BREATH);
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
			case "30634-02.htm":
			{
				qs.startQuest();
				htmltext = event;
				break;
			}
			case "REWARD":
			{
				if (hasQuestItems(player, FAIRY_BREATH))
				{
					final long count = getQuestItemsCount(player, FAIRY_BREATH);
					final long bonus = ((count >= 10) ? 5365 : 0);
					takeItems(player, FAIRY_BREATH, -1);
					giveAdena(player, (count * 50) + bonus, true);
					htmltext = "30634-05.html";
				}
				else
				{
					htmltext = "30634-06.html";
				}
				break;
			}
			case "30634-07.html":
			{
				htmltext = event;
				break;
			}
			case "30634-08.html":
			{
				qs.exitQuest(true, true);
				htmltext = event;
				break;
			}
		}
		return htmltext;
	}
	
	@Override
	public String onKill(Npc npc, Player player, boolean isSummon)
	{
		final QuestState qs = getRandomPartyMemberState(player, -1, 3, npc);
		if ((qs != null) && qs.isStarted())
		{
			giveItemRandomly(player, npc, FAIRY_BREATH, 1, 0, MOBS.get(npc.getId()), true);
		}
		return super.onKill(npc, player, isSummon);
	}
	
	@Override
	public String onTalk(Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, true);
		String htmltext = getNoQuestMsg(player);
		if (qs.isCreated())
		{
			htmltext = ((player.getLevel() >= MIN_LEVEL) ? "30634-01.htm" : "30634-03.html");
		}
		else if (qs.isStarted())
		{
			htmltext = (hasQuestItems(player, FAIRY_BREATH) ? "30634-04.html" : "30634-09.html");
		}
		return htmltext;
	}
}
