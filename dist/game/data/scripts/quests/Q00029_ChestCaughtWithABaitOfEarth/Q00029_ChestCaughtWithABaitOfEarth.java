package quests.Q00029_ChestCaughtWithABaitOfEarth;

import org.syphercore.gameserver.model.actor.Npc;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.quest.Quest;
import org.syphercore.gameserver.model.quest.QuestState;
import org.syphercore.gameserver.model.quest.State;

import quests.Q00052_WilliesSpecialBait.Q00052_WilliesSpecialBait;

public class Q00029_ChestCaughtWithABaitOfEarth extends Quest
{
	// NPCs
	private static final int WILLIE = 31574;
	private static final int ANABEL = 30909;
	// Items
	private static final int SMALL_PURPLE_TREASURE_CHEST = 6507;
	private static final int SMALL_GLASS_BOX = 7627;
	private static final int PLATED_LEATHER_GLOVES = 2455;
	
	public Q00029_ChestCaughtWithABaitOfEarth()
	{
		super(29);
		registerQuestItems(SMALL_GLASS_BOX);
		addStartNpc(WILLIE);
		addTalkId(WILLIE, ANABEL);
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
			case "31574-04.htm":
			{
				st.startQuest();
				break;
			}
			case "31574-07.htm":
			{
				if (hasQuestItems(player, SMALL_PURPLE_TREASURE_CHEST))
				{
					st.setCond(2);
					takeItems(player, SMALL_PURPLE_TREASURE_CHEST, 1);
					giveItems(player, SMALL_GLASS_BOX, 1);
				}
				else
				{
					htmltext = "31574-08.htm";
				}
				break;
			}
			case "30909-02.htm":
			{
				if (hasQuestItems(player, SMALL_GLASS_BOX))
				{
					htmltext = "30909-02.htm";
					takeItems(player, SMALL_GLASS_BOX, 1);
					giveItems(player, PLATED_LEATHER_GLOVES, 1);
					st.exitQuest(false, true);
				}
				else
				{
					htmltext = "30909-03.htm";
				}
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
				if (player.getLevel() < 48)
				{
					htmltext = "31574-02.htm";
				}
				else
				{
					final QuestState st2 = player.getQuestState(Q00052_WilliesSpecialBait.class.getSimpleName());
					if ((st2 != null) && st2.isCompleted())
					{
						htmltext = "31574-01.htm";
					}
					else
					{
						htmltext = "31574-03.htm";
					}
				}
				break;
			}
			case State.STARTED:
			{
				final int cond = st.getCond();
				switch (npc.getId())
				{
					case WILLIE:
					{
						if (cond == 1)
						{
							htmltext = (!hasQuestItems(player, SMALL_PURPLE_TREASURE_CHEST)) ? "31574-06.htm" : "31574-05.htm";
						}
						else if (cond == 2)
						{
							htmltext = "31574-09.htm";
						}
						break;
					}
					case ANABEL:
					{
						if (cond == 2)
						{
							htmltext = "30909-01.htm";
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
