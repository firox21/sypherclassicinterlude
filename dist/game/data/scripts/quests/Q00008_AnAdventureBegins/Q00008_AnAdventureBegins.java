package quests.Q00008_AnAdventureBegins;

import org.syphercore.gameserver.enums.Race;
import org.syphercore.gameserver.model.actor.Npc;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.quest.Quest;
import org.syphercore.gameserver.model.quest.QuestState;
import org.syphercore.gameserver.model.quest.State;

public class Q00008_AnAdventureBegins extends Quest
{
	// NPCs
	private static final int JASMINE = 30134;
	private static final int ROSELYN = 30355;
	private static final int HARNE = 30144;
	// Items
	private static final int ROSELYN_NOTE = 7573;
	// Rewards
	private static final int SOE_GIRAN = 7559;
	private static final int MARK_TRAVELER = 7570;
	
	public Q00008_AnAdventureBegins()
	{
		super(8);
		registerQuestItems(ROSELYN_NOTE);
		addStartNpc(JASMINE);
		addTalkId(JASMINE, ROSELYN, HARNE);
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
			case "30134-03.htm":
			{
				st.startQuest();
				break;
			}
			case "30355-02.htm":
			{
				st.setCond(2, true);
				giveItems(player, ROSELYN_NOTE, 1);
				break;
			}
			case "30144-02.htm":
			{
				st.setCond(3, true);
				takeItems(player, ROSELYN_NOTE, 1);
				break;
			}
			case "30134-06.htm":
			{
				giveItems(player, MARK_TRAVELER, 1);
				rewardItems(player, SOE_GIRAN, 1);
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
				if ((player.getLevel() >= 3) && (player.getRace() == Race.DARK_ELF))
				{
					htmltext = "30134-02.htm";
				}
				else
				{
					htmltext = "30134-01.htm";
				}
				break;
			}
			case State.STARTED:
			{
				final int cond = st.getCond();
				switch (npc.getId())
				{
					case JASMINE:
					{
						if ((cond == 1) || (cond == 2))
						{
							htmltext = "30134-04.htm";
						}
						else if (cond == 3)
						{
							htmltext = "30134-05.htm";
						}
						break;
					}
					case ROSELYN:
					{
						if (cond == 1)
						{
							htmltext = "30355-01.htm";
						}
						else if (cond == 2)
						{
							htmltext = "30355-03.htm";
						}
						break;
					}
					case HARNE:
					{
						if (cond == 2)
						{
							htmltext = "30144-01.htm";
						}
						else if (cond == 3)
						{
							htmltext = "30144-03.htm";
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
