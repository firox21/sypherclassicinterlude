package quests.not_done;

import org.syphercore.Config;
import org.syphercore.gameserver.model.quest.Quest;

public class Q10871_DeathToThePirateKing extends Quest
{
	private static final int START_NPC = 34017;
	
	public Q10871_DeathToThePirateKing()
	{
		super(10871);
		addStartNpc(START_NPC);
		addTalkId(START_NPC);
		addCondMinLevel(Config.PLAYER_MAXIMUM_LEVEL /* 70 */, getNoQuestMsg(null));
	}
}
