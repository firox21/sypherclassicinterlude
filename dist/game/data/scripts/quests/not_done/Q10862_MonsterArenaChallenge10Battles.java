package quests.not_done;

import org.syphercore.Config;
import org.syphercore.gameserver.model.quest.Quest;

public class Q10862_MonsterArenaChallenge10Battles extends Quest
{
	private static final int START_NPC = 34277;
	
	public Q10862_MonsterArenaChallenge10Battles()
	{
		super(10862);
		addStartNpc(START_NPC);
		addTalkId(START_NPC);
		addCondMinLevel(Config.PLAYER_MAXIMUM_LEVEL /* 60 */, getNoQuestMsg(null));
	}
}
