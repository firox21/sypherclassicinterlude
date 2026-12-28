package quests.not_done;

import org.syphercore.Config;
import org.syphercore.gameserver.model.quest.Quest;

public class Q00657_MonsterArenaTrialForWarriors extends Quest
{
	private static final int START_NPC = 34277;
	
	public Q00657_MonsterArenaTrialForWarriors()
	{
		super(657);
		addStartNpc(START_NPC);
		addTalkId(START_NPC);
		addCondMinLevel(Config.PLAYER_MAXIMUM_LEVEL /* 60 */, getNoQuestMsg(null));
		// addCondMaxLevel(70, getNoQuestMsg(null));
	}
}
