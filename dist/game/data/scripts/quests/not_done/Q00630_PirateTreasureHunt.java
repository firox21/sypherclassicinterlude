package quests.not_done;

import org.syphercore.Config;
import org.syphercore.gameserver.model.quest.Quest;

public class Q00630_PirateTreasureHunt extends Quest
{
	private static final int START_NPC = 34021;
	
	public Q00630_PirateTreasureHunt()
	{
		super(630);
		addStartNpc(START_NPC);
		addTalkId(START_NPC);
		addCondMinLevel(Config.PLAYER_MAXIMUM_LEVEL /* 70 */, getNoQuestMsg(null));
	}
}
