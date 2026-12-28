package quests.not_done;

import org.syphercore.Config;
import org.syphercore.gameserver.model.quest.Quest;

public class Q00911_RequestFromTheRedLibraGuildIntermediate extends Quest
{
	private static final int START_NPC = 34214;
	
	public Q00911_RequestFromTheRedLibraGuildIntermediate()
	{
		super(911);
		addStartNpc(START_NPC);
		addTalkId(START_NPC);
		addCondMinLevel(Config.PLAYER_MAXIMUM_LEVEL /* 21 */, getNoQuestMsg(null));
		// addCondMaxLevel(40, getNoQuestMsg(null));
	}
}
