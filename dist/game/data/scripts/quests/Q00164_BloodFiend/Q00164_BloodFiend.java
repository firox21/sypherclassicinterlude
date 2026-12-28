package quests.Q00164_BloodFiend;

import org.syphercore.gameserver.enums.ChatType;
import org.syphercore.gameserver.enums.Race;
import org.syphercore.gameserver.model.actor.Npc;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.quest.Quest;
import org.syphercore.gameserver.model.quest.QuestState;
import org.syphercore.gameserver.model.quest.State;
import org.syphercore.gameserver.network.NpcStringId;

public class Q00164_BloodFiend extends Quest
{
	// Item
	private static final int KIRUNAK_SKULL = 1044;
	
	public Q00164_BloodFiend()
	{
		super(164);
		registerQuestItems(KIRUNAK_SKULL);
		addStartNpc(30149);
		addTalkId(30149);
		addKillId(27021);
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
		
		if (event.equals("30149-04.htm"))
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
				if (player.getRace() == Race.DARK_ELF)
				{
					htmltext = "30149-00.htm";
				}
				else if (player.getLevel() < 21)
				{
					htmltext = "30149-02.htm";
				}
				else
				{
					htmltext = "30149-03.htm";
				}
				break;
			}
			case State.STARTED:
			{
				if (hasQuestItems(player, KIRUNAK_SKULL))
				{
					htmltext = "30149-06.htm";
					takeItems(player, KIRUNAK_SKULL, 1);
					giveAdena(player, 42130, true);
					st.exitQuest(false, true);
				}
				else
				{
					htmltext = "30149-05.htm";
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
	
	@Override
	public String onKill(Npc npc, Player killer, boolean isSummon)
	{
		final QuestState qs = getQuestState(killer, false);
		if ((qs != null) && qs.isCond(1))
		{
			npc.broadcastSay(ChatType.GENERAL, NpcStringId.I_HAVE_FULFILLED_MY_CONTRACT_WITH_TRADER_CREAMEES);
			giveItems(killer, KIRUNAK_SKULL, 1);
			qs.setCond(2, true);
		}
		return super.onKill(npc, killer, isSummon);
	}
}
