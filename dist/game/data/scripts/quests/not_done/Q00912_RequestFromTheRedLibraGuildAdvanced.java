package quests.not_done;

import org.syphercore.Config;
import org.syphercore.gameserver.model.quest.Quest;

public class Q00912_RequestFromTheRedLibraGuildAdvanced extends Quest
{
	private static final int START_NPC = 34214;
	
	public Q00912_RequestFromTheRedLibraGuildAdvanced()
	{
		super(912);
		addStartNpc(START_NPC);
		addTalkId(START_NPC);
		addCondMinLevel(Config.PLAYER_MAXIMUM_LEVEL /* 41 */, getNoQuestMsg(null));
		// addCondMaxLevel(60, getNoQuestMsg(null));
	}
}
