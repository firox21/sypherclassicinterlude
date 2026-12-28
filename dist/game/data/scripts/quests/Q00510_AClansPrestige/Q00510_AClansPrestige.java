package quests.Q00510_AClansPrestige;

import org.syphercore.Config;
import org.syphercore.gameserver.enums.QuestSound;
import org.syphercore.gameserver.model.actor.Npc;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.clan.Clan;
import org.syphercore.gameserver.model.quest.Quest;
import org.syphercore.gameserver.model.quest.QuestState;
import org.syphercore.gameserver.model.quest.State;
import org.syphercore.gameserver.network.serverpackets.PledgeShowInfoUpdate;
import org.syphercore.gameserver.network.serverpackets.SystemMessage;

/**
 * A Clan's Prestige (510)
 */
public class Q00510_AClansPrestige extends Quest
{
	// NPC
	private static final int VALDIS = 31331;
	// Quest Item
	private static final int TYRANNOSAURUS_CLAW = 8767;
	
	private static final int[] MOBS =
	{
		22215,
		22216,
		22217
	};
	
	public Q00510_AClansPrestige()
	{
		super(510);
		addStartNpc(VALDIS);
		addTalkId(VALDIS);
		addKillId(MOBS);
	}
	
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, false);
		if (qs == null)
		{
			return getNoQuestMsg(player);
		}
		
		switch (event)
		{
			case "31331-3.html":
			{
				qs.startQuest();
				break;
			}
			case "31331-6.html":
			{
				qs.exitQuest(true, true);
				break;
			}
		}
		return event;
	}
	
	@Override
	public String onKill(Npc npc, Player player, boolean isSummon)
	{
		final Clan clan = player.getClan();
		if (clan == null)
		{
			return null;
		}
		
		QuestState qs = null;
		if (player.isClanLeader())
		{
			qs = getQuestState(player, false);
		}
		else
		{
			final Player pleader = clan.getLeader().getPlayer();
			if ((pleader != null) && player.isInsideRadius3D(pleader, Config.ALT_PARTY_RANGE))
			{
				qs = getQuestState(pleader, false);
			}
		}
		
		if ((qs != null) && qs.isStarted())
		{
			rewardItems(player, TYRANNOSAURUS_CLAW, 1);
			playSound(player, QuestSound.ITEMSOUND_QUEST_ITEMGET);
		}
		return null;
	}
	
	@Override
	public String onTalk(Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, true);
		final Clan clan = player.getClan();
		String htmltext = getNoQuestMsg(player);
		switch (qs.getState())
		{
			case State.CREATED:
			{
				htmltext = ((clan == null) || !player.isClanLeader() || (clan.getLevel() < 5)) ? "31331-0.htm" : "31331-1.htm";
				break;
			}
			case State.STARTED:
			{
				if ((clan == null) || !player.isClanLeader())
				{
					qs.exitQuest(true, true);
					return "31331-8.html";
				}
				
				if (!hasQuestItems(player, TYRANNOSAURUS_CLAW))
				{
					htmltext = "31331-4.html";
				}
				else
				{
					htmltext = "31331-7.html";
					if (!player.isSimulatingTalking())
					{
						final int count = (int) getQuestItemsCount(player, TYRANNOSAURUS_CLAW);
						final int reward = (count < 10) ? (30 * count) : (59 + (30 * count));
						playSound(player, QuestSound.ITEMSOUND_QUEST_FANFARE_1);
						takeItems(player, TYRANNOSAURUS_CLAW, -1);
						clan.addReputationScore(reward);
						player.sendPacket(new SystemMessage("You have successfully completed a clan quest. " + reward + " points have been added to your clan's reputation score."));
						clan.broadcastToOnlineMembers(new PledgeShowInfoUpdate(clan));
					}
				}
				break;
			}
			default:
			{
				break;
			}
		}
		return htmltext;
	}
}
