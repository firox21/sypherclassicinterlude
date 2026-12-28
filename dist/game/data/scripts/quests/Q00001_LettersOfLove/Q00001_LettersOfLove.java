package quests.Q00001_LettersOfLove;

import org.syphercore.gameserver.model.actor.Npc;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.quest.Quest;
import org.syphercore.gameserver.model.quest.QuestState;
import org.syphercore.gameserver.model.quest.State;

public class Q00001_LettersOfLove extends Quest
{
	// NPCs
	private static final int DARIN = 30048;
	private static final int ROXXY = 30006;
	private static final int BAULRO = 30033;
	// Items
	private static final int DARIN_LETTER = 687;
	private static final int ROXXY_KERCHIEF = 688;
	private static final int DARIN_RECEIPT = 1079;
	private static final int BAULRO_POTION = 1080;
	// Reward
	private static final int ADENA = 57;
	
	public Q00001_LettersOfLove()
	{
		super(1);
		registerQuestItems(DARIN_LETTER, ROXXY_KERCHIEF, DARIN_RECEIPT, BAULRO_POTION);
		addStartNpc(DARIN);
		addTalkId(DARIN, ROXXY, BAULRO);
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
		
		if (event.equals("30048-06.htm"))
		{
			st.startQuest();
			giveItems(player, DARIN_LETTER, 1);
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
				htmltext = (player.getLevel() < 2) ? "30048-01.htm" : "30048-02.htm";
				break;
			}
			case State.STARTED:
			{
				final int cond = st.getCond();
				switch (npc.getId())
				{
					case DARIN:
					{
						if (cond == 1)
						{
							htmltext = "30048-07.htm";
						}
						else if (cond == 2)
						{
							htmltext = "30048-08.htm";
							st.setCond(3, true);
							takeItems(player, ROXXY_KERCHIEF, 1);
							giveItems(player, DARIN_RECEIPT, 1);
						}
						else if (cond == 3)
						{
							htmltext = "30048-09.htm";
						}
						else if (cond == 4)
						{
							htmltext = "30048-10.htm";
							takeItems(player, BAULRO_POTION, 1);
							giveItems(player, ADENA, 450);
							st.exitQuest(false, true);
						}
						break;
					}
					case ROXXY:
					{
						if (cond == 1)
						{
							htmltext = "30006-01.htm";
							st.setCond(2, true);
							takeItems(player, DARIN_LETTER, 1);
							giveItems(player, ROXXY_KERCHIEF, 1);
						}
						else if (cond == 2)
						{
							htmltext = "30006-02.htm";
						}
						else if (cond > 2)
						{
							htmltext = "30006-03.htm";
						}
						break;
					}
					case BAULRO:
					{
						if (cond == 3)
						{
							htmltext = "30033-01.htm";
							st.setCond(4, true);
							takeItems(player, DARIN_RECEIPT, 1);
							giveItems(player, BAULRO_POTION, 1);
						}
						else if (cond == 4)
						{
							htmltext = "30033-02.htm";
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
