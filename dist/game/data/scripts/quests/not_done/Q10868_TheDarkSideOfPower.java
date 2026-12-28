package quests.not_done;

import org.syphercore.Config;
import org.syphercore.gameserver.model.quest.Quest;

public class Q10868_TheDarkSideOfPower extends Quest
{
	private static final int START_NPC = 34022;
	
	public Q10868_TheDarkSideOfPower()
	{
		super(10868);
		addStartNpc(START_NPC);
		addTalkId(START_NPC);
		addCondMinLevel(Config.PLAYER_MAXIMUM_LEVEL /* 70 */, getNoQuestMsg(null));
	}
}
