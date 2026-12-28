package quests.not_done;

import org.syphercore.Config;
import org.syphercore.gameserver.model.quest.Quest;

public class Q00913_RequestFromTheRedLibraGuildSuperAdvanced extends Quest
{
	private static final int START_NPC = 34214;
	
	public Q00913_RequestFromTheRedLibraGuildSuperAdvanced()
	{
		super(913);
		addStartNpc(START_NPC);
		addTalkId(START_NPC);
		addCondMinLevel(Config.PLAYER_MAXIMUM_LEVEL /* 61 */, getNoQuestMsg(null));
	}
}
