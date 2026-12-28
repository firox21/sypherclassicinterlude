package village_master.ClanMaster;

import java.util.HashMap;
import java.util.Map;

import org.syphercore.gameserver.enums.SkillFinishType;
import org.syphercore.gameserver.model.actor.Npc;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.clan.Clan;
import org.syphercore.gameserver.model.clan.ClanMember;
import org.syphercore.gameserver.model.events.EventType;
import org.syphercore.gameserver.model.events.ListenerRegisterType;
import org.syphercore.gameserver.model.events.annotations.RegisterEvent;
import org.syphercore.gameserver.model.events.annotations.RegisterType;
import org.syphercore.gameserver.model.events.impl.creature.player.OnPlayerClanDestroy;
import org.syphercore.gameserver.model.events.impl.creature.player.OnPlayerClanJoin;
import org.syphercore.gameserver.model.events.impl.creature.player.OnPlayerClanLeaderChange;
import org.syphercore.gameserver.model.events.impl.creature.player.OnPlayerClanLeft;
import org.syphercore.gameserver.model.events.impl.creature.player.OnPlayerClanLvlUp;
import org.syphercore.gameserver.model.events.impl.creature.player.OnPlayerLogin;
import org.syphercore.gameserver.model.events.impl.creature.player.OnPlayerLogout;
import org.syphercore.gameserver.model.events.impl.creature.player.OnPlayerProfessionChange;
import org.syphercore.gameserver.model.skill.CommonSkill;

import ai.AbstractNpcAI;

public class ClanMaster extends AbstractNpcAI
{
	// @formatter:off
	private static final int[] NPCS =
	{
		30026,30031,30037,30066,30070,30109,30115,30120,30154,30174,
		30175,30176,30187,30191,30195,30288,30289,30290,30297,30358,
		30373,30462,30474,30498,30499,30500,30503,30504,30505,30508,
		30511,30512,30513,30520,30525,30565,30594,30595,30676,30677,
		30681,30685,30687,30689,30694,30699,30704,30845,30847,30849,
		30854,30857,30862,30865,30894,30897,30900,30905,30910,30913,
	};
	// @formatter:on
	private static final int CLAN_ADVENT_LEVEL = 8;
	private static final Map<String, String> LEADER_REQUIRED = new HashMap<>();
	static
	{
		LEADER_REQUIRED.put("9000-03.htm", "9000-03-no.htm");
		LEADER_REQUIRED.put("9000-04.htm", "9000-04-no.htm");
		LEADER_REQUIRED.put("9000-05.htm", "9000-05-no.htm");
		LEADER_REQUIRED.put("9000-07.htm", "9000-07-no.htm");
		LEADER_REQUIRED.put("9000-12a.htm", "9000-07-no.htm");
		LEADER_REQUIRED.put("9000-12b.htm", "9000-07-no.htm");
		LEADER_REQUIRED.put("9000-13a.htm", "9000-07-no.htm");
		LEADER_REQUIRED.put("9000-13b.htm", "9000-07-no.htm");
		LEADER_REQUIRED.put("9000-14a.htm", "9000-07-no.htm");
		LEADER_REQUIRED.put("9000-14b.htm", "9000-07-no.htm");
		LEADER_REQUIRED.put("9000-15.htm", "9000-07-no.htm");
	}
	
	private ClanMaster()
	{
		addStartNpc(NPCS);
		addTalkId(NPCS);
	}
	
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		if (LEADER_REQUIRED.containsKey(event) && !player.isClanLeader())
		{
			return LEADER_REQUIRED.get(event);
		}
		return event;
	}
	
	@Override
	public String onTalk(Npc npc, Player talker)
	{
		return "9000-01.htm";
	}
	
	@RegisterEvent(EventType.ON_PLAYER_LOGIN)
	@RegisterType(ListenerRegisterType.GLOBAL_PLAYERS)
	public void onPlayerLogin(OnPlayerLogin event)
	{
		final Player player = event.getPlayer();
		final Clan clan = player.getClan();
		if (clan == null)
		{
			removeClanAdvent(player);
			return;
		}
		
		if (player.isClanLeader())
		{
			refreshClanAdvent(clan);
		}
		else
		{
			applyClanAdvent(player);
		}
	}
	
	@RegisterEvent(EventType.ON_PLAYER_LOGOUT)
	@RegisterType(ListenerRegisterType.GLOBAL_PLAYERS)
	public void onPlayerLogout(OnPlayerLogout event)
	{
		final Player player = event.getPlayer();
		final Clan clan = player.getClan();
		if (clan == null)
		{
			removeClanAdvent(player);
			return;
		}
		
		if (player.isClanLeader())
		{
			removeClanAdventFromOnlineMembers(clan);
		}
		else
		{
			removeClanAdvent(player);
		}
	}
	
	@RegisterEvent(EventType.ON_PLAYER_PROFESSION_CHANGE)
	@RegisterType(ListenerRegisterType.GLOBAL_PLAYERS)
	public void onProfessionChange(OnPlayerProfessionChange event)
	{
		applyClanAdvent(event.getPlayer());
	}
	
	@RegisterEvent(EventType.ON_PLAYER_CLAN_JOIN)
	@RegisterType(ListenerRegisterType.GLOBAL_PLAYERS)
	public void onPlayerClanJoin(OnPlayerClanJoin event)
	{
		final ClanMember member = event.getClanMember();
		if ((member != null) && member.isOnline())
		{
			applyClanAdvent(member.getPlayer());
		}
	}
	
	@RegisterEvent(EventType.ON_PLAYER_CLAN_LEFT)
	@RegisterType(ListenerRegisterType.GLOBAL_PLAYERS)
	public void onPlayerClanLeft(OnPlayerClanLeft event)
	{
		final ClanMember member = event.getClanMember();
		if ((member != null) && member.isOnline())
		{
			removeClanAdvent(member.getPlayer());
		}
	}
	
	@RegisterEvent(EventType.ON_PLAYER_CLAN_LEVELUP)
	@RegisterType(ListenerRegisterType.GLOBAL_PLAYERS)
	public void onClanLevelUp(OnPlayerClanLvlUp event)
	{
		refreshClanAdvent(event.getClan());
	}
	
	@RegisterEvent(EventType.ON_PLAYER_CLAN_LEADER_CHANGE)
	@RegisterType(ListenerRegisterType.GLOBAL_PLAYERS)
	public void onClanLeaderChange(OnPlayerClanLeaderChange event)
	{
		refreshClanAdvent(event.getClan(), event.getNewLeader());
	}
	
	@RegisterEvent(EventType.ON_PLAYER_CLAN_DESTROY)
	@RegisterType(ListenerRegisterType.GLOBAL_PLAYERS)
	public void onClanDestroy(OnPlayerClanDestroy event)
	{
		removeClanAdventFromOnlineMembers(event.getClan());
	}
	
	private static boolean isClanAdventActive(Clan clan)
	{
		return isClanAdventActive(clan, clan != null ? clan.getLeader() : null);
	}
	
	private static boolean isClanAdventActive(Clan clan, ClanMember leader)
	{
		return (clan != null) && (leader != null) && (clan.getLevel() >= CLAN_ADVENT_LEVEL) && leader.isOnline();
	}
	
	private static void refreshClanAdvent(Clan clan)
	{
		refreshClanAdvent(clan, clan != null ? clan.getLeader() : null);
	}
	
	private static void refreshClanAdvent(Clan clan, ClanMember leader)
	{
		if (clan == null)
		{
			return;
		}
		
		if (isClanAdventActive(clan, leader))
		{
			applyClanAdventToOnlineMembers(clan);
		}
		else
		{
			removeClanAdventFromOnlineMembers(clan);
		}
	}
	
	private static void applyClanAdventToOnlineMembers(Clan clan)
	{
		for (ClanMember member : clan.getMembers())
		{
			if (member.isOnline())
			{
				applyClanAdvent(member.getPlayer());
			}
		}
	}
	
	private static void removeClanAdventFromOnlineMembers(Clan clan)
	{
		for (ClanMember member : clan.getMembers())
		{
			if (member.isOnline())
			{
				removeClanAdvent(member.getPlayer());
			}
		}
	}
	
	private static void applyClanAdvent(Player player)
	{
		if (player == null)
		{
			return;
		}
		
		final Clan clan = player.getClan();
		if (!isClanAdventActive(clan))
		{
			removeClanAdvent(player);
			return;
		}
		
		if (player.isAcademyMember())
		{
			removeClanAdvent(player);
			return;
		}
		
		if (player.isAffectedBySkill(CommonSkill.CLAN_ADVENT.getId()))
		{
			return;
		}
		
		CommonSkill.CLAN_ADVENT.getSkill().applyEffects(player, player);
	}
	
	private static void removeClanAdvent(Player player)
	{
		if (player == null)
		{
			return;
		}
		
		player.getEffectList().stopSkillEffects(SkillFinishType.REMOVED, CommonSkill.CLAN_ADVENT.getId());
	}
	
	public static void main(String[] args)
	{
		new ClanMaster();
	}
}
