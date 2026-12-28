package quests.Q00320_BonesTellTheFuture;

import org.syphercore.gameserver.enums.QuestSound;
import org.syphercore.gameserver.enums.Race;
import org.syphercore.gameserver.model.actor.Npc;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.quest.Quest;
import org.syphercore.gameserver.model.quest.QuestState;
import org.syphercore.gameserver.model.quest.State;

public class Q00320_BonesTellTheFuture extends Quest
{
	// Item
	private static final int BONE_FRAGMENT = 809;
	
	public Q00320_BonesTellTheFuture()
	{
		super(320);
		registerQuestItems(BONE_FRAGMENT);
		addStartNpc(30359); // Kaitar
		addTalkId(30359);
		addKillId(20517, 20518);
	}
	
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		String htmltext = event;
		final QuestState st = getQuestState(player, false);
		if (st == null)
		{
			return htmltext;
		}
		
		if (event.equals("30359-04.htm"))
		{
			st.startQuest();
		}
		
		return event;
	}
	
	@Override
	public String onTalk(Npc npc, Player player)
	{
		String htmltext = getNoQuestMsg(player);
		final QuestState st = getQuestState(player, true);
		
		switch (st.getState())
		{
			case State.CREATED:
			{
				if (player.getRace() != Race.DARK_ELF)
				{
					htmltext = "30359-00.htm";
				}
				else if (player.getLevel() < 10)
				{
					htmltext = "30359-02.htm";
				}
				else
				{
					htmltext = "30359-03.htm";
				}
				break;
			}
			case State.STARTED:
			{
				if (st.isCond(1))
				{
					htmltext = "30359-05.htm";
				}
				else
				{
					htmltext = "30359-06.htm";
					takeItems(player, BONE_FRAGMENT, -1);
					giveAdena(player, 8470, true);
					st.exitQuest(true, true);
				}
				break;
			}
		}
		
		return htmltext;
	}
	
	@Override
	public String onKill(Npc npc, Player player, boolean isPet)
	{
		final QuestState st = getQuestState(player, false);
		if ((st == null) || !st.isCond(1))
		{
			return null;
		}
		
		if (getRandom(100) < (npc.getId() == 20517 ? 18 : 20))
		{
			giveItems(player, BONE_FRAGMENT, 1);
			if (getQuestItemsCount(player, BONE_FRAGMENT) < 10)
			{
				playSound(player, QuestSound.ITEMSOUND_QUEST_ITEMGET);
			}
			else
			{
				st.setCond(2, true);
			}
		}
		
		return null;
	}
}
