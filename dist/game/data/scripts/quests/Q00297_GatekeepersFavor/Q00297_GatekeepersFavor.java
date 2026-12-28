package quests.Q00297_GatekeepersFavor;

import org.syphercore.gameserver.enums.QuestSound;
import org.syphercore.gameserver.model.actor.Npc;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.quest.Quest;
import org.syphercore.gameserver.model.quest.QuestState;
import org.syphercore.gameserver.model.quest.State;

public class Q00297_GatekeepersFavor extends Quest
{
	// Item
	private static final int STARSTONE = 1573;
	// Reward
	private static final int GATEKEEPER_TOKEN = 1659;
	
	public Q00297_GatekeepersFavor()
	{
		super(297);
		registerQuestItems(STARSTONE);
		addStartNpc(30540); // Wirphy
		addTalkId(30540);
		addKillId(20521); // Whinstone Golem
	}
	
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		final String htmltext = event;
		final QuestState st = getQuestState(player, false);
		if (st == null)
		{
			return htmltext;
		}
		
		if (event.equals("30540-03.htm"))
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
				htmltext = (player.getLevel() < 15) ? "30540-01.htm" : "30540-02.htm";
				break;
			}
			case State.STARTED:
			{
				if (st.isCond(1))
				{
					htmltext = "30540-04.htm";
				}
				else
				{
					htmltext = "30540-05.htm";
					takeItems(player, STARSTONE, -1);
					rewardItems(player, GATEKEEPER_TOKEN, 2);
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
		
		if (getRandomBoolean())
		{
			giveItems(player, STARSTONE, 1);
			if (getQuestItemsCount(player, STARSTONE) < 20)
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
