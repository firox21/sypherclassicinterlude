package quests.Q00358_IllegitimateChildOfTheGoddess;

import org.syphercore.gameserver.enums.QuestSound;
import org.syphercore.gameserver.model.actor.Npc;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.quest.Quest;
import org.syphercore.gameserver.model.quest.QuestState;
import org.syphercore.gameserver.model.quest.State;

public class Q00358_IllegitimateChildOfTheGoddess extends Quest
{
	// Item
	private static final int SCALE = 5868;
	// Reward
	private static final int[] REWARD =
	{
		6329,
		6331,
		6333,
		6335,
		6337,
		6339,
		5364,
		5366
	};
	
	public Q00358_IllegitimateChildOfTheGoddess()
	{
		super(358);
		registerQuestItems(SCALE);
		addStartNpc(30862); // Oltlin
		addTalkId(30862);
		addKillId(20672, 20673); // Trives, Falibati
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
		
		if (event.equals("30862-05.htm"))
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
				htmltext = (player.getLevel() < 63) ? "30862-01.htm" : "30862-02.htm";
				break;
			}
			case State.STARTED:
			{
				if (st.isCond(1))
				{
					htmltext = "30862-06.htm";
				}
				else
				{
					htmltext = "30862-07.htm";
					takeItems(player, SCALE, -1);
					giveItems(player, REWARD[getRandom(REWARD.length)], 1);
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
		
		if (getRandom(100) < (npc.getId() == 20672 ? 68 : 66))
		{
			giveItems(player, SCALE, 1);
			if (getQuestItemsCount(player, SCALE) < 108)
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
