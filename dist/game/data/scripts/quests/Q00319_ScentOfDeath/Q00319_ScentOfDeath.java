package quests.Q00319_ScentOfDeath;

import org.syphercore.gameserver.enums.QuestSound;
import org.syphercore.gameserver.model.actor.Npc;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.quest.Quest;
import org.syphercore.gameserver.model.quest.QuestState;
import org.syphercore.gameserver.model.quest.State;

public class Q00319_ScentOfDeath extends Quest
{
	// Item
	private static final int ZOMBIE_SKIN = 1045;
	
	public Q00319_ScentOfDeath()
	{
		super(319);
		registerQuestItems(ZOMBIE_SKIN);
		addStartNpc(30138); // Minaless
		addTalkId(30138);
		addKillId(20015, 20020);
	}
	
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		String htmltext = event;
		final QuestState st = getQuestState(player, false);
		if (st == null)
		{
			return htmltext;
		}
		
		if (event.equals("30138-04.htm"))
		{
			st.startQuest();
		}
		
		return htmltext;
	}
	
	@Override
	public String onTalk(Npc npc, Player player)
	{
		String htmltext = getNoQuestMsg(player);
		final QuestState st = getQuestState(player, true);
		
		switch (st.getState())
		{
			case State.CREATED:
			{
				htmltext = (player.getLevel() < 11) ? "30138-02.htm" : "30138-03.htm";
				break;
			}
			case State.STARTED:
			{
				if (st.isCond(1))
				{
					htmltext = "30138-05.htm";
				}
				else
				{
					htmltext = "30138-06.htm";
					takeItems(player, ZOMBIE_SKIN, -1);
					giveAdena(player, 3350, true);
					rewardItems(player, 1060, 1);
					st.exitQuest(true, true);
				}
				break;
			}
		}
		return htmltext;
	}
	
	@Override
	public String onKill(Npc npc, Player player, boolean isPet)
	{
		final QuestState st = getQuestState(player, false);
		if ((st == null) || !st.isCond(1))
		{
			return null;
		}
		
		if (getRandom(10) < 2)
		{
			giveItems(player, ZOMBIE_SKIN, 1);
			if (getQuestItemsCount(player, ZOMBIE_SKIN) < 5)
			{
				playSound(player, QuestSound.ITEMSOUND_QUEST_ITEMGET);
			}
			else
			{
				st.setCond(2, true);
			}
		}
		
		return null;
	}
}
