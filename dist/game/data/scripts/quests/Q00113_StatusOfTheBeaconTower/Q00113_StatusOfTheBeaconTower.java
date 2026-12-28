package quests.Q00113_StatusOfTheBeaconTower;

import org.syphercore.gameserver.model.actor.Npc;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.quest.Quest;
import org.syphercore.gameserver.model.quest.QuestState;
import org.syphercore.gameserver.model.quest.State;

public class Q00113_StatusOfTheBeaconTower extends Quest
{
	// NPCs
	private static final int MOIRA = 31979;
	private static final int TORRANT = 32016;
	// Item
	private static final int BOX = 8086;
	
	public Q00113_StatusOfTheBeaconTower()
	{
		super(113);
		registerQuestItems(BOX);
		addStartNpc(MOIRA);
		addTalkId(MOIRA, TORRANT);
	}
	
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		final String htmltext = event;
		final QuestState st = player.getQuestState(getName());
		if (st == null)
		{
			return htmltext;
		}
		
		if (event.equals("31979-02.htm"))
		{
			st.startQuest();
			giveItems(player, BOX, 1);
		}
		else if (event.equals("32016-02.htm"))
		{
			takeItems(player, BOX, 1);
			giveAdena(player, 21578, true);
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
				htmltext = (player.getLevel() < 40) ? "31979-00.htm" : "31979-01.htm";
				break;
			}
			case State.STARTED:
			{
				switch (npc.getId())
				{
					case MOIRA:
					{
						htmltext = "31979-03.htm";
						break;
					}
					case TORRANT:
					{
						htmltext = "32016-01.htm";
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