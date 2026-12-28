package quests.Q00013_ParcelDelivery;

import org.syphercore.gameserver.model.actor.Npc;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.quest.Quest;
import org.syphercore.gameserver.model.quest.QuestState;
import org.syphercore.gameserver.model.quest.State;

public class Q00013_ParcelDelivery extends Quest
{
	// NPCs
	private static final int FUNDIN = 31274;
	private static final int VULCAN = 31539;
	// Item
	private static final int PACKAGE = 7263;
	
	public Q00013_ParcelDelivery()
	{
		super(13);
		registerQuestItems(PACKAGE);
		addStartNpc(FUNDIN);
		addTalkId(FUNDIN, VULCAN);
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
		
		if (event.equals("31274-2.htm"))
		{
			st.startQuest();
			giveItems(player, PACKAGE, 1);
		}
		else if (event.equals("31539-1.htm"))
		{
			takeItems(player, PACKAGE, 1);
			giveAdena(player, 82656, true);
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
				htmltext = (player.getLevel() < 74) ? "31274-1.htm" : "31274-0.htm";
				break;
			}
			case State.STARTED:
			{
				switch (npc.getId())
				{
					case FUNDIN:
					{
						htmltext = "31274-2.htm";
						break;
					}
					case VULCAN:
					{
						htmltext = "31539-0.htm";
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
