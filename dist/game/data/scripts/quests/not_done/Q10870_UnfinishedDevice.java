package quests.not_done;

import org.syphercore.Config;
import org.syphercore.gameserver.model.quest.Quest;

public class Q10870_UnfinishedDevice extends Quest
{
	private static final int START_NPC = 34021;
	
	public Q10870_UnfinishedDevice()
	{
		super(10870);
		addStartNpc(START_NPC);
		addTalkId(START_NPC);
		addCondMinLevel(Config.PLAYER_MAXIMUM_LEVEL /* 70 */, getNoQuestMsg(null));
	}
}
