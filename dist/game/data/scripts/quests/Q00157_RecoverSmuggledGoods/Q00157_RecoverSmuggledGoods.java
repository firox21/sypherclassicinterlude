package quests.Q00157_RecoverSmuggledGoods;

import org.syphercore.gameserver.enums.QuestSound;
import org.syphercore.gameserver.model.actor.Npc;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.quest.Quest;
import org.syphercore.gameserver.model.quest.QuestState;
import org.syphercore.gameserver.model.quest.State;

public class Q00157_RecoverSmuggledGoods extends Quest
{
	// Item
	private static final int ADAMANTITE_ORE = 1024;
	// Reward
	private static final int BUCKLER = 20;
	
	public Q00157_RecoverSmuggledGoods()
	{
		super(157);
		registerQuestItems(ADAMANTITE_ORE);
		addStartNpc(30005); // Wilford
		addTalkId(30005);
		addKillId(20121); // Toad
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
		
		if (event.equals("30005-05.htm"))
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
				htmltext = (player.getLevel() < 5) ? "30005-02.htm" : "30005-03.htm";
				break;
			}
			case State.STARTED:
			{
				final int cond = st.getCond();
				if (cond == 1)
				{
					htmltext = "30005-06.htm";
				}
				else if (cond == 2)
				{
					htmltext = "30005-07.htm";
					takeItems(player, ADAMANTITE_ORE, -1);
					giveItems(player, BUCKLER, 1);
					st.exitQuest(false, true);
				}
				break;
			}
			case State.COMPLETED:
			{
				htmltext = getAlreadyCompletedMsg(player);
				break;
			}
		}
		return htmltext;
	}
	
	@Override
	public String onKill(Npc npc, Player killer, boolean isSummon)
	{
		final QuestState qs = getQuestState(killer, false);
		if ((qs != null) && qs.isCond(1) && (getRandom(10) < 4) && (getQuestItemsCount(killer, ADAMANTITE_ORE) < 20))
		{
			giveItems(killer, ADAMANTITE_ORE, 1);
			if (getQuestItemsCount(killer, ADAMANTITE_ORE) >= 20)
			{
				qs.setCond(2, true);
			}
			else
			{
				playSound(killer, QuestSound.ITEMSOUND_QUEST_ITEMGET);
			}
		}
		return super.onKill(npc, killer, isSummon);
	}
}
