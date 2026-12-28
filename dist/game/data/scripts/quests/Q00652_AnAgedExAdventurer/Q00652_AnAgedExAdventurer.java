package quests.Q00652_AnAgedExAdventurer;

import org.syphercore.gameserver.model.actor.Npc;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.quest.Quest;
import org.syphercore.gameserver.model.quest.QuestState;
import org.syphercore.gameserver.model.quest.State;

/**
 * An Aged Ex-Adventurer (652)
 */
public class Q00652_AnAgedExAdventurer extends Quest
{
	// NPCs
	private static final int TANTAN = 32012;
	private static final int SARA = 30180;
	// Items
	private static final int SOULSHOT_C = 1464;
	private static final int ENCHANT_ARMOR_D = 956;
	
	public Q00652_AnAgedExAdventurer()
	{
		super(652);
		addStartNpc(TANTAN);
		addTalkId(TANTAN, SARA);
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
		if (event.equals("32012-04.htm"))
		{
			if (getQuestItemsCount(player, SOULSHOT_C) < 100)
			{
				return "32012-05.htm";
			}
			
			qs.startQuest();
			takeItems(player, SOULSHOT_C, 100);
			npc.deleteMe();
			htmltext = event;
		}
		else if (event.equals("32012-03.html"))
		{
			htmltext = event;
		}
		return htmltext;
	}
	
	@Override
	public String onTalk(Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, true);
		String htmltext = getNoQuestMsg(player);
		switch (npc.getId())
		{
			case TANTAN:
			{
				switch (qs.getState())
				{
					case State.CREATED:
					{
						htmltext = (player.getLevel() >= 46) ? "32012-01.htm" : "32012-01a.htm";
						break;
					}
					case State.STARTED:
					{
						htmltext = "32012-02.html";
						break;
					}
				}
				break;
			}
			case SARA:
			{
				if (qs.isStarted())
				{
					if (getRandom(10) <= 4)
					{
						giveItems(player, ENCHANT_ARMOR_D, 1);
						giveAdena(player, 5026, true);
						htmltext = "30180-01.html";
					}
					else
					{
						giveAdena(player, 10000, true);
						htmltext = "30180-02.html";
					}
					qs.exitQuest(true, true);
				}
				break;
			}
		}
		return htmltext;
	}
}