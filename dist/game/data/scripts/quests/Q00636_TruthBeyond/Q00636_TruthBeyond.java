package quests.Q00636_TruthBeyond;

import org.syphercore.gameserver.model.actor.Npc;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.quest.Quest;
import org.syphercore.gameserver.model.quest.QuestState;
import org.syphercore.gameserver.model.quest.State;

public class Q00636_TruthBeyond extends Quest
{
	// NPCs
	private static final int ELIYAH = 31329;
	private static final int FLAURON = 32010;
	
	// Item
	private static final int VISITOR_MARK = 8064;
	
	public Q00636_TruthBeyond()
	{
		super(636);
		addStartNpc(ELIYAH);
		addTalkId(ELIYAH, FLAURON);
		addEnterZoneId(30100);
	}
	
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		final String htmltext = event;
		final QuestState qs = player.getQuestState(getName());
		if (qs == null)
		{
			return htmltext;
		}
		
		if (event.equals("31329-04.htm"))
		{
			qs.startQuest();
		}
		else if (event.equals("32010-02.htm"))
		{
			giveItems(player, VISITOR_MARK, 1);
			qs.unset("cond");
			qs.exitQuest(true, true);
		}
		
		return htmltext;
	}
	
	@Override
	public String onTalk(Npc npc, Player player)
	{
		String htmltext = getNoQuestMsg(player);
		final QuestState qs = getQuestState(player, true);
		
		final int npcId = npc.getId();
		final int id = qs.getState();
		final int cond = qs.getCond();
		if ((cond == 0) && (id == State.CREATED))
		{
			if (npcId == ELIYAH)
			{
				if (player.getLevel() > 72)
				{
					htmltext = "31329-02.htm";
				}
				else
				{
					htmltext = "31329-01.htm";
					qs.exitQuest(true);
				}
			}
		}
		else if (id == State.STARTED)
		{
			if (npcId == ELIYAH)
			{
				htmltext = "31329-05.htm";
			}
			else if (npcId == FLAURON)
			{
				if (cond == 1)
				{
					htmltext = "32010-01.htm";
					qs.setCond(2);
				}
				else
				{
					htmltext = "32010-03.htm";
				}
			}
		}
		
		return htmltext;
	}
}