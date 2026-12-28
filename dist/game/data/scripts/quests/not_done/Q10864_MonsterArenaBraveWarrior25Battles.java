package quests.not_done;

import org.syphercore.Config;
import org.syphercore.gameserver.model.quest.Quest;

public class Q10864_MonsterArenaBraveWarrior25Battles extends Quest
{
	private static final int START_NPC = 34277;
	
	public Q10864_MonsterArenaBraveWarrior25Battles()
	{
		super(10864);
		addStartNpc(START_NPC);
		addTalkId(START_NPC);
		addCondMinLevel(Config.PLAYER_MAXIMUM_LEVEL /* 60 */, getNoQuestMsg(null));
	}
}
