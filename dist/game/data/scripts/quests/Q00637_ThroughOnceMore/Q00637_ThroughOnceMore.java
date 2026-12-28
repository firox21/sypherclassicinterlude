package quests.Q00637_ThroughOnceMore;

import org.syphercore.Config;
import org.syphercore.gameserver.enums.QuestSound;
import org.syphercore.gameserver.model.actor.Npc;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.quest.Quest;
import org.syphercore.gameserver.model.quest.QuestState;
import org.syphercore.gameserver.model.quest.State;

/**
 * Through the Gate Once More (637)<br>
 * Original Jython script by BiTi! and DrLecter.
 */
public class Q00637_ThroughOnceMore extends Quest
{
	private static final int FLAURON = 32010;
	private static final int[] MOBS =
	{
		21565,
		21566,
		21567
	};
	private static final int VISITOR_MARK = 8064;
	private static final int FADED_MARK = 8065;
	private static final int NECRO_HEART = 8066;
	private static final int MARK = 8067;
	
	private static final double DROP_CHANCE = 90;
	
	public Q00637_ThroughOnceMore()
	{
		super(637);
		addStartNpc(FLAURON);
		addTalkId(FLAURON);
		addKillId(MOBS);
		registerQuestItems(NECRO_HEART);
	}
	
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, false);
		if (qs == null)
		{
			return null;
		}
		
		if ("32010-03.htm".equals(event))
		{
			qs.startQuest();
		}
		else if ("32010-10.htm".equals(event))
		{
			qs.exitQuest(true, true);
		}
		return event;
	}
	
	@Override
	public String onKill(Npc npc, Player player, boolean isSummon)
	{
		final QuestState qs = getQuestState(player, false);
		if ((qs != null) && (qs.getState() == State.STARTED))
		{
			final long count = getQuestItemsCount(player, NECRO_HEART);
			if (count < 10)
			{
				int chance = (int) (Config.RATE_QUEST_DROP * DROP_CHANCE);
				int numItems = chance / 100;
				chance = chance % 100;
				if (getRandom(100) < chance)
				{
					numItems++;
				}
				if (numItems > 0)
				{
					if ((count + numItems) >= 10)
					{
						numItems = 10 - (int) count;
						qs.setCond(2, true);
					}
					else
					{
						playSound(player, QuestSound.ITEMSOUND_QUEST_ITEMGET);
					}
					
					giveItems(player, NECRO_HEART, numItems);
				}
			}
		}
		return null;
	}
	
	@Override
	public String onTalk(Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, true);
		final byte id = qs.getState();
		if (id == State.CREATED)
		{
			if (player.getLevel() > 72)
			{
				if (hasQuestItems(player, FADED_MARK))
				{
					return "32010-02.htm";
				}
				if (hasQuestItems(player, VISITOR_MARK))
				{
					qs.exitQuest(true, true);
					return "32010-01a.htm";
				}
				if (hasQuestItems(player, MARK))
				{
					qs.exitQuest(true, true);
					return "32010-0.htm";
				}
			}
			qs.exitQuest(true, true);
			return "32010-01.htm";
		}
		else if (id == State.STARTED)
		{
			if ((qs.isCond(2)) && (getQuestItemsCount(player, NECRO_HEART) == 10))
			{
				takeItems(player, NECRO_HEART, 10);
				takeItems(player, FADED_MARK, 1);
				giveItems(player, MARK, 1);
				giveItems(player, 8273, 10);
				qs.exitQuest(true, true);
				return "32010-05.htm";
			}
			return "32010-04.htm";
		}
		return getNoQuestMsg(player);
	}
}