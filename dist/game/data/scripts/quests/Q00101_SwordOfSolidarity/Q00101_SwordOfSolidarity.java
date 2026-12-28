package quests.Q00101_SwordOfSolidarity;

import org.syphercore.gameserver.enums.QuestSound;
import org.syphercore.gameserver.enums.Race;
import org.syphercore.gameserver.model.actor.Npc;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.quest.Quest;
import org.syphercore.gameserver.model.quest.QuestState;
import org.syphercore.gameserver.model.quest.State;
import org.syphercore.gameserver.network.serverpackets.SocialAction;

import quests.Q00281_HeadForTheHills.Q00281_HeadForTheHills;

public class Q00101_SwordOfSolidarity extends Quest
{
	// NPCs
	private static final int ROIEN = 30008;
	private static final int ALTRAN = 30283;
	// Items
	private static final int BROKEN_SWORD_HANDLE = 739;
	private static final int BROKEN_BLADE_BOTTOM = 740;
	private static final int BROKEN_BLADE_TOP = 741;
	private static final int ROIENS_LETTER = 796;
	private static final int DIR_TO_RUINS = 937;
	private static final int ALTRANS_NOTE = 742;
	private static final int SWORD_OF_SOLIDARITY = 738;
	private static final int LESSER_HEALING_POT = 1060;
	private static final int ECHO_BATTLE = 4412;
	private static final int ECHO_LOVE = 4413;
	private static final int ECHO_SOLITUDE = 4414;
	private static final int ECHO_FEAST = 4415;
	private static final int ECHO_CELEBRATION = 4416;
	
	public Q00101_SwordOfSolidarity()
	{
		super(101);
		registerQuestItems(BROKEN_SWORD_HANDLE, BROKEN_BLADE_BOTTOM, BROKEN_BLADE_TOP);
		addStartNpc(ROIEN);
		addTalkId(ROIEN, ALTRAN);
		addKillId(20361, 20362);
	}
	
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		final String htmltext = event;
		final QuestState st = getQuestState(player, false);
		if (st == null)
		{
			return htmltext;
		}
		
		switch (event)
		{
			case "30008-03.htm":
			{
				st.startQuest();
				giveItems(player, ROIENS_LETTER, 1);
				break;
			}
			case "30283-02.htm":
			{
				st.setCond(2, true);
				takeItems(player, ROIENS_LETTER, 1);
				giveItems(player, DIR_TO_RUINS, 1);
				break;
			}
			case "30283-06.htm":
			{
				takeItems(player, BROKEN_SWORD_HANDLE, 1);
				giveItems(player, SWORD_OF_SOLIDARITY, 1);
				giveItems(player, LESSER_HEALING_POT, 100);
				// Give newbie reward if player is eligible
				Q00281_HeadForTheHills.giveNewbieReward(player);
				giveItems(player, ECHO_BATTLE, 10);
				giveItems(player, ECHO_LOVE, 10);
				giveItems(player, ECHO_SOLITUDE, 10);
				giveItems(player, ECHO_FEAST, 10);
				giveItems(player, ECHO_CELEBRATION, 10);
				player.broadcastPacket(new SocialAction(player.getObjectId(), 3));
				st.exitQuest(false, true);
				break;
			}
		}
		
		return htmltext;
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
				if (player.getRace() != Race.HUMAN)
				{
					htmltext = "30008-01a.htm";
				}
				else if (player.getLevel() < 9)
				{
					htmltext = "30008-01.htm";
				}
				else
				{
					htmltext = "30008-02.htm";
				}
				break;
			}
			case State.STARTED:
			{
				final int cond = (st.getCond());
				switch (npc.getId())
				{
					case ROIEN:
					{
						if (cond == 1)
						{
							htmltext = "30008-04.htm";
						}
						else if (cond == 2)
						{
							htmltext = "30008-03a.htm";
						}
						else if (cond == 3)
						{
							htmltext = "30008-06.htm";
						}
						else if (cond == 4)
						{
							htmltext = "30008-05.htm";
							st.setCond(5, true);
							takeItems(player, ALTRANS_NOTE, 1);
							giveItems(player, BROKEN_SWORD_HANDLE, 1);
						}
						else if (cond == 5)
						{
							htmltext = "30008-05a.htm";
						}
						break;
					}
					case ALTRAN:
					{
						if (cond == 1)
						{
							htmltext = "30283-01.htm";
						}
						else if (cond == 2)
						{
							htmltext = "30283-03.htm";
						}
						else if (cond == 3)
						{
							htmltext = "30283-04.htm";
							st.setCond(4, true);
							takeItems(player, DIR_TO_RUINS, 1);
							takeItems(player, BROKEN_BLADE_TOP, 1);
							takeItems(player, BROKEN_BLADE_BOTTOM, 1);
							giveItems(player, ALTRANS_NOTE, 1);
						}
						else if (cond == 4)
						{
							htmltext = "30283-04a.htm";
						}
						else if (cond == 5)
						{
							htmltext = "30283-05.htm";
						}
						break;
					}
				}
				break;
			}
			case State.COMPLETED:
			{
				htmltext = getAlreadyCompletedMsg(player);
				break;
			}
		}
		
		return htmltext;
	}
	
	@Override
	public String onKill(Npc npc, Player killer, boolean isSummon)
	{
		final QuestState qs = getQuestState(killer, false);
		if ((qs != null) && qs.isCond(2) && (getRandom(5) == 0))
		{
			if (!hasQuestItems(killer, BROKEN_BLADE_TOP))
			{
				giveItems(killer, BROKEN_BLADE_TOP, 1);
				if (hasQuestItems(killer, BROKEN_BLADE_BOTTOM))
				{
					qs.setCond(3, true);
				}
				else
				{
					playSound(killer, QuestSound.ITEMSOUND_QUEST_ITEMGET);
				}
			}
			else if (!hasQuestItems(killer, BROKEN_BLADE_BOTTOM))
			{
				giveItems(killer, BROKEN_BLADE_BOTTOM, 1);
				if (hasQuestItems(killer, BROKEN_BLADE_TOP))
				{
					qs.setCond(3, true);
				}
				else
				{
					playSound(killer, QuestSound.ITEMSOUND_QUEST_ITEMGET);
				}
			}
		}
		return super.onKill(npc, killer, isSummon);
	}
}
