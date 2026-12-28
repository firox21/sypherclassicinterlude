package quests.not_done;

import org.syphercore.Config;
import org.syphercore.gameserver.model.quest.Quest;

public class Q00664_QuarrelsTime extends Quest
{
	private static final int START_NPC = 34021;
	
	public Q00664_QuarrelsTime()
	{
		super(664);
		addStartNpc(START_NPC);
		addTalkId(START_NPC);
		addCondMinLevel(Config.PLAYER_MAXIMUM_LEVEL /* 70 */, getNoQuestMsg(null));
	}
}
