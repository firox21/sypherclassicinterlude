package quests.Q00112_WalkOfFate;

import org.syphercore.gameserver.model.actor.Npc;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.quest.Quest;
import org.syphercore.gameserver.model.quest.QuestState;
import org.syphercore.gameserver.model.quest.State;

public class Q00112_WalkOfFate extends Quest
{
	// NPCs
	private static final int LIVINA = 30572;
	private static final int KARUDA = 32017;
	// Rewards
	private static final int ENCHANT_D = 956;
	
	public Q00112_WalkOfFate()
	{
		super(112);
		addStartNpc(LIVINA);
		addTalkId(LIVINA, KARUDA);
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
		
		if (event.equals("30572-02.htm"))
		{
			st.startQuest();
		}
		else if (event.equals("32017-02.htm"))
		{
			giveItems(player, ENCHANT_D, 1);
			giveAdena(player, 4665, true);
			st.exitQuest(false, true);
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
				htmltext = (player.getLevel() < 20) ? "30572-00.htm" : "30572-01.htm";
				break;
			}
			case State.STARTED:
			{
				switch (npc.getId())
				{
					case LIVINA:
					{
						htmltext = "30572-03.htm";
						break;
					}
					case KARUDA:
					{
						htmltext = "32017-01.htm";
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
