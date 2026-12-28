package quests.not_done;

import org.syphercore.Config;
import org.syphercore.gameserver.model.quest.Quest;

public class Q10863_MonsterArenaNewChallenge15Battles extends Quest
{
	private static final int START_NPC = 34277;
	
	public Q10863_MonsterArenaNewChallenge15Battles()
	{
		super(10863);
		addStartNpc(START_NPC);
		addTalkId(START_NPC);
		addCondMinLevel(Config.PLAYER_MAXIMUM_LEVEL /* 60 */, getNoQuestMsg(null));
	}
}
