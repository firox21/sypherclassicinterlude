package quests.Q00036_MakeASewingKit;

import org.syphercore.gameserver.enums.QuestSound;
import org.syphercore.gameserver.model.actor.Npc;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.quest.Quest;
import org.syphercore.gameserver.model.quest.QuestState;
import org.syphercore.gameserver.model.quest.State;

import quests.Q00037_MakeFormalWear.Q00037_MakeFormalWear;

public class Q00036_MakeASewingKit extends Quest
{
	// Items
	private static final int REINFORCED_STEEL = 7163;
	private static final int ARTISANS_FRAME = 1891;
	private static final int ORIHARUKON = 1893;
	// Reward
	private static final int SEWING_KIT = 7078;
	
	public Q00036_MakeASewingKit()
	{
		super(36);
		registerQuestItems(REINFORCED_STEEL);
		addStartNpc(30847); // Ferris
		addTalkId(30847);
		addKillId(20566); // Iron Golem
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
			case "30847-1.htm":
			{
				st.startQuest();
				break;
			}
			case "30847-3.htm":
			{
				st.setCond(3, true);
				takeItems(player, REINFORCED_STEEL, 5);
				break;
			}
			case "30847-5.htm":
			{
				if ((getQuestItemsCount(player, ORIHARUKON) >= 10) && (getQuestItemsCount(player, ARTISANS_FRAME) >= 10))
				{
					takeItems(player, ARTISANS_FRAME, 10);
					takeItems(player, ORIHARUKON, 10);
					giveItems(player, SEWING_KIT, 1);
					st.exitQuest(false, true);
				}
				else
				{
					htmltext = "30847-4a.htm";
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
				if (player.getLevel() >= 60)
				{
					final QuestState fwear = player.getQuestState(Q00037_MakeFormalWear.class.getSimpleName());
					if ((fwear != null) && fwear.isCond(6))
					{
						htmltext = "30847-0.htm";
					}
					else
					{
						htmltext = "30847-0a.htm";
					}
				}
				else
				{
					htmltext = "30847-0b.htm";
				}
				break;
			}
			case State.STARTED:
			{
				final int cond = st.getCond();
				if (cond == 1)
				{
					htmltext = "30847-1a.htm";
				}
				else if (cond == 2)
				{
					htmltext = "30847-2.htm";
				}
				else if (cond == 3)
				{
					htmltext = ((getQuestItemsCount(player, ORIHARUKON) < 10) || (getQuestItemsCount(player, ARTISANS_FRAME) < 10)) ? "30847-4a.htm" : "30847-4.htm";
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
	public String onKill(Npc npc, Player player, boolean isSummon)
	{
		final Player member = getRandomPartyMember(player, 1);
		if ((member != null) && getRandomBoolean())
		{
			giveItems(member, REINFORCED_STEEL, 1);
			if (getQuestItemsCount(member, REINFORCED_STEEL) >= 5)
			{
				getQuestState(member, false).setCond(2, true);
			}
			else
			{
				playSound(member, QuestSound.ITEMSOUND_QUEST_ITEMGET);
			}
		}
		return super.onKill(npc, player, isSummon);
	}
}
