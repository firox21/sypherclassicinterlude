package quests.Q00313_CollectSpores;

import org.syphercore.gameserver.enums.QuestSound;
import org.syphercore.gameserver.model.actor.Npc;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.quest.Quest;
import org.syphercore.gameserver.model.quest.QuestState;
import org.syphercore.gameserver.model.quest.State;

public class Q00313_CollectSpores extends Quest
{
	// Item
	private static final int SPORE_SAC = 1118;
	
	public Q00313_CollectSpores()
	{
		super(313);
		registerQuestItems(SPORE_SAC);
		addStartNpc(30150); // Herbiel
		addTalkId(30150);
		addKillId(20509); // Spore Fungus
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
		
		if (event.equals("30150-05.htm"))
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
				htmltext = (player.getLevel() < 8) ? "30150-02.htm" : "30150-03.htm";
				break;
			}
			case State.STARTED:
			{
				if (st.isCond(1))
				{
					htmltext = "30150-06.htm";
				}
				else
				{
					htmltext = "30150-07.htm";
					takeItems(player, SPORE_SAC, -1);
					giveAdena(player, 3500, true);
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
		
		if (getRandom(10) < 4)
		{
			giveItems(player, SPORE_SAC, 1);
			if (getQuestItemsCount(player, SPORE_SAC) < 10)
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
