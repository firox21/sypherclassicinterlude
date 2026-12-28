package quests.Q00654_JourneyToASettlement;

import org.syphercore.gameserver.model.actor.Npc;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.quest.Quest;
import org.syphercore.gameserver.model.quest.QuestState;
import org.syphercore.gameserver.model.quest.State;

import quests.Q00119_LastImperialPrince.Q00119_LastImperialPrince;

public class Q00654_JourneyToASettlement extends Quest
{
	// Item
	private static final int ANTELOPE_SKIN = 8072;
	// Reward
	private static final int FORCE_FIELD_REMOVAL_SCROLL = 8073;
	
	public Q00654_JourneyToASettlement()
	{
		super(654);
		registerQuestItems(ANTELOPE_SKIN);
		addStartNpc(31453); // Nameless Spirit
		addTalkId(31453);
		addKillId(21294, 21295); // Canyon Antelope, Canyon Antelope Slave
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
		
		switch (event)
		{
			case "31453-02.htm":
			{
				st.startQuest();
				break;
			}
			case "31453-03.htm":
			{
				st.setCond(2, true);
				break;
			}
			case "31453-06.htm":
			{
				takeItems(player, ANTELOPE_SKIN, -1);
				giveItems(player, FORCE_FIELD_REMOVAL_SCROLL, 1);
				st.exitQuest(true, true);
				break;
			}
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
				final QuestState prevSt = player.getQuestState(Q00119_LastImperialPrince.class.getSimpleName());
				htmltext = ((prevSt == null) || !prevSt.isCompleted() || (player.getLevel() < 74)) ? "31453-00.htm" : "31453-01.htm";
				break;
			}
			case State.STARTED:
			{
				final int cond = st.getCond();
				if (cond == 1)
				{
					htmltext = "31453-02.htm";
				}
				else if (cond == 2)
				{
					htmltext = "31453-04.htm";
				}
				else if (cond == 3)
				{
					htmltext = "31453-05.htm";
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
		if ((st == null) || !st.isCond(2))
		{
			return null;
		}
		
		if ((getRandom(100) < 5) && hasQuestItems(player, ANTELOPE_SKIN))
		{
			giveItems(player, ANTELOPE_SKIN, 1);
			st.setCond(3, true);
		}
		
		return null;
	}
}
