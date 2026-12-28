package events.EveTheFortuneTeller;

import org.syphercore.gameserver.model.actor.Npc;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.quest.LongTimeEvent;

/**
 * Eve the Fortune Teller Returns<br>
 * Info - http://www.lineage2.com/en/news/events/11182015-eve-the-fortune-teller-returns.php
 */
public class EveTheFortuneTeller extends LongTimeEvent
{
	// NPCs
	private static final int EVE = 31855;
	
	private EveTheFortuneTeller()
	{
		addStartNpc(EVE);
		addFirstTalkId(EVE);
		addTalkId(EVE);
		addSpawnId(EVE);
	}
	
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		String htmltext = null;
		switch (event)
		{
			case "31855.htm":
			case "31855-1.htm":
			{
				htmltext = event;
				break;
			}
			case "FortuneReadingGame":
			{
				// Lucky Game system is not available on Interlude packs.
				player.sendMessage("Fortune Reading is not available on this server.");
				break;
			}
			case "LuxuryFortuneReadingGame":
			{
				// Lucky Game system is not available on Interlude packs.
				player.sendMessage("Luxury Fortune Reading is not available on this server.");
				break;
			}
		}
		return htmltext;
	}
	
	@Override
	public String onFirstTalk(Npc npc, Player player)
	{
		return "31855.htm";
	}
	
	public static void main(String[] args)
	{
		new EveTheFortuneTeller();
	}
}