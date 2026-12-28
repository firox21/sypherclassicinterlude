package quests.Q10866_PunitiveOperationOnTheDevilIsle;

import org.syphercore.gameserver.model.actor.Npc;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.quest.Quest;
import org.syphercore.gameserver.model.quest.QuestState;
import org.syphercore.gameserver.network.NpcStringId;

/**
 * Punitive Operation on the Devil Isle (10866)
 */
public class Q10866_PunitiveOperationOnTheDevilIsle extends Quest
{
	// NPCs
	private static final int RODEMAI = 30756;
	private static final int EIN = 34017;
	private static final int FETHIN = 34019;
	private static final int NIKIA = 34020;
	// Misc
	private static final int MIN_LEVEL = 70;
	
	public Q10866_PunitiveOperationOnTheDevilIsle()
	{
		super(10866);
		addStartNpc(RODEMAI);
		addTalkId(RODEMAI, EIN, FETHIN, NIKIA);
		setQuestNameNpcStringId(NpcStringId.LV_70_PUNITIVE_OPERATION_ON_THE_DEVIL_S_ISLE);
	}
	
	@Override
	public boolean checkPartyMember(Player member, Npc npc)
	{
		final QuestState qs = getQuestState(member, false);
		return ((qs != null) && qs.isStarted());
	}
	
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, false);
		if (qs == null)
		{
			return null;
		}
		
		String htmltext = null;
		switch (event)
		{
			case "30756-02.htm":
			{
				qs.startQuest();
				htmltext = event;
				break;
			}
			case "34017-02.html":
			{
				qs.setCond(2, true);
				htmltext = event;
				break;
			}
			case "34019-02.html":
			{
				qs.setCond(3, true);
				htmltext = event;
				break;
			}
			case "34020-02.html":
			{
				if (qs.isStarted())
				{
					addExpAndSp(player, 150000, 4500);
					giveAdena(player, 13136, true);
					qs.exitQuest(false, true);
					htmltext = event;
				}
				break;
			}
		}
		return htmltext;
	}
	
	@Override
	public String onTalk(Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, true);
		String htmltext = getNoQuestMsg(player);
		if (qs.isCreated())
		{
			htmltext = (player.getLevel() >= MIN_LEVEL) ? "30756-01.htm" : "no_lvl.html";
		}
		else if (qs.isStarted())
		{
			switch (npc.getId())
			{
				case RODEMAI:
				{
					if (qs.isCond(1))
					{
						htmltext = "30756-02.html";
					}
					break;
				}
				case EIN:
				{
					if (qs.isCond(1))
					{
						htmltext = "34017-01.html";
					}
					else if (qs.isCond(2))
					{
						htmltext = "34017-02.html";
					}
					break;
				}
				case FETHIN:
				{
					if (qs.isCond(2))
					{
						htmltext = "34019-01.html";
					}
					else if (qs.isCond(3))
					{
						htmltext = "34019-02.html";
					}
					break;
				}
				case NIKIA:
				{
					if (qs.isCond(3))
					{
						htmltext = "34020-01.html";
					}
					break;
				}
			}
		}
		else if (qs.isCompleted())
		{
			if (npc.getId() == RODEMAI)
			{
				htmltext = getAlreadyCompletedMsg(player);
			}
		}
		return htmltext;
	}
}