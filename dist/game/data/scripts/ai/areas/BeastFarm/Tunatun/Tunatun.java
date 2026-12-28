package ai.areas.BeastFarm.Tunatun;

import org.syphercore.gameserver.model.actor.Npc;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.quest.QuestState;

import ai.AbstractNpcAI;
import quests.Q00020_BringUpWithLove.Q00020_BringUpWithLove;

/**
 * Beast Herder Tunatun AI.
 */
public class Tunatun extends AbstractNpcAI
{
	// NPC
	private static final int TUNATUN = 31537;
	
	// Item
	private static final int BEAST_HANDLERS_WHIP = 15473;
	
	// Misc
	private static final int MIN_LEVEL = 82;
	
	private Tunatun()
	{
		addStartNpc(TUNATUN);
		addFirstTalkId(TUNATUN);
		addTalkId(TUNATUN);
	}
	
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		if ("Whip".equals(event))
		{
			if (hasQuestItems(player, BEAST_HANDLERS_WHIP))
			{
				return "31537-01.html";
			}
			
			final QuestState qs = player.getQuestState(Q00020_BringUpWithLove.class.getSimpleName());
			if ((qs == null) && (player.getLevel() < MIN_LEVEL))
			{
				return "31537-02.html";
			}
			else if ((qs != null) || (player.getLevel() >= MIN_LEVEL))
			{
				giveItems(player, BEAST_HANDLERS_WHIP, 1);
				return "31537-03.html";
			}
		}
		
		return event;
	}
	
	public static void main(String[] args)
	{
		new Tunatun();
	}
}
