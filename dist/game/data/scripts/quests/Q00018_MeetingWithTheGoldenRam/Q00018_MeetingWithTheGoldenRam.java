package quests.Q00018_MeetingWithTheGoldenRam;

import org.syphercore.gameserver.model.actor.Npc;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.quest.Quest;
import org.syphercore.gameserver.model.quest.QuestState;
import org.syphercore.gameserver.model.quest.State;

public class Q00018_MeetingWithTheGoldenRam extends Quest
{
	// NPCs
	private static final int DONAL = 31314;
	private static final int DAISY = 31315;
	private static final int ABERCROMBIE = 31555;
	// Items
	private static final int SUPPLY_BOX = 7245;
	
	public Q00018_MeetingWithTheGoldenRam()
	{
		super(18);
		
		registerQuestItems(SUPPLY_BOX);
		addStartNpc(DONAL);
		addTalkId(DONAL, DAISY, ABERCROMBIE);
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
			case "31314-03.htm":
			{
				st.startQuest();
				break;
			}
			case "31315-02.htm":
			{
				st.setCond(2, true);
				giveItems(player, SUPPLY_BOX, 1);
				break;
			}
			case "31555-02.htm":
			{
				takeItems(player, SUPPLY_BOX, 1);
				giveAdena(player, 15000, true);
				addExpAndSp(player, 50000, 0);
				st.exitQuest(false, true);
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
				htmltext = (player.getLevel() < 66) ? "31314-02.htm" : "31314-01.htm";
				break;
			}
			case State.STARTED:
			{
				final int cond = st.getCond();
				switch (npc.getId())
				{
					case DONAL:
					{
						htmltext = "31314-04.htm";
						break;
					}
					case DAISY:
					{
						if (cond == 1)
						{
							htmltext = "31315-01.htm";
						}
						else if (cond == 2)
						{
							htmltext = "31315-03.htm";
						}
						break;
					}
					case ABERCROMBIE:
					{
						if (cond == 2)
						{
							htmltext = "31555-01.htm";
						}
						break;
					}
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
}