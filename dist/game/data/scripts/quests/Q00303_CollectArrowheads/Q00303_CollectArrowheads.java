package quests.Q00303_CollectArrowheads;

import org.syphercore.gameserver.enums.QuestSound;
import org.syphercore.gameserver.model.actor.Npc;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.quest.Quest;
import org.syphercore.gameserver.model.quest.QuestState;
import org.syphercore.gameserver.model.quest.State;

public class Q00303_CollectArrowheads extends Quest
{
	// Item
	private static final int ORCISH_ARROWHEAD = 963;
	
	public Q00303_CollectArrowheads()
	{
		super(303);
		registerQuestItems(ORCISH_ARROWHEAD);
		addStartNpc(30029); // Minia
		addTalkId(30029);
		addKillId(20361);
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
		
		if (event.equals("30029-03.htm"))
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
				htmltext = (player.getLevel() < 10) ? "30029-01.htm" : "30029-02.htm";
				break;
			}
			case State.STARTED:
			{
				if (st.isCond(1))
				{
					htmltext = "30029-04.htm";
				}
				else
				{
					htmltext = "30029-05.htm";
					takeItems(player, ORCISH_ARROWHEAD, -1);
					giveAdena(player, 1000, true);
					addExpAndSp(player, 2000, 0);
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
		
		if (getRandom(10) < 6)
		{
			giveItems(player, ORCISH_ARROWHEAD, 1);
			if (getQuestItemsCount(player, ORCISH_ARROWHEAD) < 10)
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
