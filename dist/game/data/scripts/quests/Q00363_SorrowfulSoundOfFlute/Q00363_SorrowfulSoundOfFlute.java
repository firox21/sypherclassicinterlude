package quests.Q00363_SorrowfulSoundOfFlute;

import org.syphercore.gameserver.enums.QuestSound;
import org.syphercore.gameserver.model.actor.Npc;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.quest.Quest;
import org.syphercore.gameserver.model.quest.QuestState;
import org.syphercore.gameserver.model.quest.State;

/**
 * Sorrowful Sound of Flute (363)
 */
public class Q00363_SorrowfulSoundOfFlute extends Quest
{
	// NPCs
	private static final int ALDO = 30057;
	private static final int HOLVAS = 30058;
	private static final int POITAN = 30458;
	private static final int RANSPO = 30594;
	private static final int OPIX = 30595;
	private static final int NANARIN = 30956;
	private static final int BARBADO = 30959;
	// Items
	private static final int EVENT_CLOTHES = 4318;
	private static final int NANARINS_FLUTE = 4319;
	private static final int SABRINS_BLACK_BEER = 4320;
	private static final int THEME_OF_SOLITUDE = 4420;
	// Misc
	private static final int MIN_LEVEL = 15;
	
	public Q00363_SorrowfulSoundOfFlute()
	{
		super(363);
		addStartNpc(NANARIN);
		addTalkId(NANARIN, POITAN, RANSPO, ALDO, HOLVAS, OPIX, BARBADO);
		registerQuestItems(EVENT_CLOTHES, NANARINS_FLUTE, SABRINS_BLACK_BEER);
	}
	
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, false);
		if (qs == null)
		{
			return null;
		}
		
		String htmltext = null;
		switch (event)
		{
			case "START":
			{
				if (player.getLevel() >= MIN_LEVEL)
				{
					qs.startQuest();
					qs.setMemoState(2);
					htmltext = "30956-02.htm";
				}
				else
				{
					htmltext = "30956-03.htm";
				}
				break;
			}
			case "30956-05.html":
			{
				giveItems(player, EVENT_CLOTHES, 1);
				qs.setMemoState(4);
				qs.setCond(3, true);
				htmltext = event;
				break;
			}
			case "30956-06.html":
			{
				giveItems(player, NANARINS_FLUTE, 1);
				qs.setMemoState(4);
				qs.setCond(3, true);
				htmltext = event;
				break;
			}
			case "30956-07.html":
			{
				giveItems(player, SABRINS_BLACK_BEER, 1);
				qs.setMemoState(4);
				qs.setCond(3, true);
				htmltext = event;
				break;
			}
		}
		return htmltext;
	}
	
	@Override
	public String onTalk(Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, true);
		String htmltext = getNoQuestMsg(player);
		switch (qs.getState())
		{
			case State.CREATED:
			{
				if (npc.getId() == NANARIN)
				{
					htmltext = "30956-01.htm";
				}
				break;
			}
			case State.STARTED:
			{
				switch (npc.getId())
				{
					case NANARIN:
					{
						switch (qs.getMemoState())
						{
							case 2:
							{
								htmltext = "30956-04.html";
								break;
							}
							case 4:
							{
								htmltext = "30956-08.html";
								break;
							}
							case 5:
							{
								rewardItems(player, THEME_OF_SOLITUDE, 1);
								qs.exitQuest(true, true);
								htmltext = "30956-09.html";
								break;
							}
							case 6:
							{
								qs.exitQuest(true, false);
								playSound(player, QuestSound.ITEMSOUND_QUEST_GIVEUP);
								htmltext = "30956-10.html";
								break;
							}
						}
						break;
					}
					case POITAN:
					{
						if (qs.isMemoState(2) && ((qs.getInt("ex") % 100) < 10))
						{
							final int ex = qs.getInt("ex");
							qs.set("ex", ex + 11);
							switch (getRandom(3))
							{
								case 0:
								{
									htmltext = "30458-01.html";
									break;
								}
								case 1:
								{
									htmltext = "30458-02.html";
									break;
								}
								case 2:
								{
									htmltext = "30458-03.html";
									break;
								}
							}
							qs.setCond(2, true);
						}
						else if ((qs.getMemoState() >= 2) && ((qs.getInt("ex") % 100) >= 10))
						{
							htmltext = "30458-04.html";
						}
						break;
					}
					case RANSPO:
					{
						if (qs.isMemoState(2) && ((qs.getInt("ex") % 10000) < 1000))
						{
							final int ex = qs.getInt("ex");
							qs.set("ex", ex + 1001);
							switch (getRandom(3))
							{
								case 0:
								{
									htmltext = "30594-01.html";
									break;
								}
								case 1:
								{
									htmltext = "30594-02.html";
									break;
								}
								case 2:
								{
									htmltext = "30594-03.html";
									break;
								}
							}
							qs.setCond(2, true);
						}
						else if ((qs.getMemoState() >= 2) && ((qs.getInt("ex") % 10000) >= 1000))
						{
							htmltext = "30594-04.html";
						}
						break;
					}
					case ALDO:
					{
						if (qs.isMemoState(2) && ((qs.getInt("ex") % 100000) < 10000))
						{
							final int ex = qs.getInt("ex");
							qs.set("ex", ex + 10001);
							switch (getRandom(3))
							{
								case 0:
								{
									htmltext = "30057-01.html";
									break;
								}
								case 1:
								{
									htmltext = "30057-02.html";
									break;
								}
								case 2:
								{
									htmltext = "30057-03.html";
									break;
								}
							}
							qs.setCond(2, true);
						}
						else if ((qs.getMemoState() >= 2) && ((qs.getInt("ex") % 100000) >= 10000))
						{
							htmltext = "30057-04.html";
						}
						break;
					}
					case HOLVAS:
					{
						if (qs.isMemoState(2) && ((qs.getInt("ex") % 1000) < 100))
						{
							final int ex = qs.getInt("ex");
							qs.set("ex", ex + 101);
							switch (getRandom(3))
							{
								case 0:
								{
									htmltext = "30058-01.html";
									break;
								}
								case 1:
								{
									htmltext = "30058-02.html";
									break;
								}
								case 2:
								{
									htmltext = "30058-03.html";
									break;
								}
							}
							qs.setCond(2, true);
						}
						else if ((qs.getMemoState() >= 2) && ((qs.getInt("ex") % 1000) >= 100))
						{
							htmltext = "30058-04.html";
						}
						break;
					}
					case OPIX:
					{
						if (qs.isMemoState(2) && (qs.getInt("ex") < 100000))
						{
							final int ex = qs.getInt("ex");
							qs.set("ex", ex + 100001);
							switch (getRandom(3))
							{
								case 0:
								{
									htmltext = "30595-01.html";
									break;
								}
								case 1:
								{
									htmltext = "30595-02.html";
									break;
								}
								case 2:
								{
									htmltext = "30595-03.html";
									break;
								}
							}
							qs.setCond(2, true);
						}
						else if ((qs.getMemoState() >= 2) && (qs.getInt("ex") >= 100000))
						{
							htmltext = "30595-04.html";
						}
						break;
					}
					case BARBADO:
					{
						if (qs.isMemoState(4))
						{
							final int ex = (qs.getInt("ex") % 10) * 20;
							if (getRandom(100) < ex)
							{
								if (hasQuestItems(player, EVENT_CLOTHES))
								{
									takeItems(player, EVENT_CLOTHES, -1);
								}
								else if (hasQuestItems(player, NANARINS_FLUTE))
								{
									takeItems(player, NANARINS_FLUTE, -1);
								}
								else if (hasQuestItems(player, SABRINS_BLACK_BEER))
								{
									takeItems(player, SABRINS_BLACK_BEER, -1);
								}
								qs.setMemoState(5);
								qs.setCond(4, true);
								htmltext = "30959-01.html";
							}
							else
							{
								qs.setMemoState(6);
								qs.setCond(4, true);
								htmltext = "30959-02.html";
							}
						}
						else if (qs.getMemoState() >= 5)
						{
							htmltext = "30959-03.html";
						}
						break;
					}
				}
				break;
			}
		}
		return htmltext;
	}
}
