package quests.not_done;

import org.syphercore.Config;
import org.syphercore.gameserver.model.quest.Quest;

public class Q00910_RequestFromTheRedLibraGuildBasic extends Quest
{
	private static final int START_NPC = 34214;
	
	public Q00910_RequestFromTheRedLibraGuildBasic()
	{
		super(910);
		addStartNpc(START_NPC);
		addTalkId(START_NPC);
		addCondMinLevel(Config.PLAYER_MAXIMUM_LEVEL /* 1 */, getNoQuestMsg(null));
		// addCondMaxLevel(20, getNoQuestMsg(null));
	}
}
