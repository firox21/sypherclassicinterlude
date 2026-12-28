package quests.Q00431_WeddingMarch;

import org.syphercore.gameserver.enums.QuestSound;
import org.syphercore.gameserver.model.actor.Npc;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.quest.Quest;
import org.syphercore.gameserver.model.quest.QuestState;
import org.syphercore.gameserver.model.quest.State;

public class Q00431_WeddingMarch extends Quest
{
	// NPC
	private static final int KANTABILON = 31042;
	// Item
	private static final int SILVER_CRYSTAL = 7540;
	// Reward
	private static final int WEDDING_ECHO_CRYSTAL = 7062;
	
	public Q00431_WeddingMarch()
	{
		super(431);
		registerQuestItems(SILVER_CRYSTAL);
		addStartNpc(KANTABILON);
		addTalkId(KANTABILON);
		addKillId(20786, 20787);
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
		
		if (event.equals("31042-02.htm"))
		{
			st.startQuest();
		}
		else if (event.equals("31042-05.htm"))
		{
			if (getQuestItemsCount(player, SILVER_CRYSTAL) < 50)
			{
				htmltext = "31042-03.htm";
			}
			else
			{
				takeItems(player, SILVER_CRYSTAL, -1);
				giveItems(player, WEDDING_ECHO_CRYSTAL, 25);
				st.exitQuest(true, true);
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
				htmltext = (player.getLevel() < 38) ? "31042-00.htm" : "31042-01.htm";
				break;
			}
			case State.STARTED:
			{
				final int cond = st.getCond();
				if (cond == 1)
				{
					htmltext = "31042-02.htm";
				}
				else if (cond == 2)
				{
					htmltext = (getQuestItemsCount(player, SILVER_CRYSTAL) < 50) ? "31042-03.htm" : "31042-04.htm";
				}
				break;
			}
		}
		
		return htmltext;
	}
	
	@Override
	public String onKill(Npc npc, Player player, boolean isPet)
	{
		final QuestState qs = getRandomPartyMemberState(player, 1, 3, npc);
		if (qs == null)
		{
			return null;
		}
		final Player partyMember = qs.getPlayer();
		
		final QuestState st = getQuestState(partyMember, false);
		if (st == null)
		{
			return null;
		}
		
		if (getRandomBoolean())
		{
			giveItems(partyMember, SILVER_CRYSTAL, 1);
			if (getQuestItemsCount(partyMember, SILVER_CRYSTAL) < 50)
			{
				playSound(partyMember, QuestSound.ITEMSOUND_QUEST_ITEMGET);
			}
			else
			{
				st.setCond(2, true);
			}
		}
		
		return null;
	}
}
