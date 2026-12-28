package quests.Q00277_GatekeepersOffering;

import org.syphercore.gameserver.enums.QuestSound;
import org.syphercore.gameserver.model.actor.Npc;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.quest.Quest;
import org.syphercore.gameserver.model.quest.QuestState;
import org.syphercore.gameserver.model.quest.State;

public class Q00277_GatekeepersOffering extends Quest
{
	// Item
	private static final int STARSTONE = 1572;
	// Reward
	private static final int GATEKEEPER_CHARM = 1658;
	
	public Q00277_GatekeepersOffering()
	{
		super(277);
		addStartNpc(30576); // Tamil
		addTalkId(30576);
		addKillId(20333); // Graystone Golem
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
		
		if (event.equals("30576-03.htm"))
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
				htmltext = (player.getLevel() < 15) ? "30576-01.htm" : "30576-02.htm";
				break;
			}
			case State.STARTED:
			{
				if (st.isCond(1))
				{
					htmltext = "30576-04.htm";
				}
				else
				{
					htmltext = "30576-05.htm";
					takeItems(player, STARSTONE, -1);
					rewardItems(player, GATEKEEPER_CHARM, 2);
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
