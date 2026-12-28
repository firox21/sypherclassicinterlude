package ai.areas.Rune.RuneCastle.Venom;

import java.util.ArrayList;
import java.util.List;

import org.syphercore.gameserver.ai.CtrlIntention;
import org.syphercore.gameserver.enums.ChatType;
import org.syphercore.gameserver.enums.TeleportWhereType;
import org.syphercore.gameserver.instancemanager.CastleManager;
import org.syphercore.gameserver.instancemanager.GlobalVariablesManager;
import org.syphercore.gameserver.model.Location;
import org.syphercore.gameserver.model.actor.Npc;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.events.impl.sieges.OnCastleSiegeFinish;
import org.syphercore.gameserver.model.events.impl.sieges.OnCastleSiegeStart;
import org.syphercore.gameserver.model.holders.SkillHolder;
import org.syphercore.gameserver.model.siege.Castle;
import org.syphercore.gameserver.model.skill.Skill;
import org.syphercore.gameserver.model.zone.ZoneId;
import org.syphercore.gameserver.network.NpcStringId;

import ai.AbstractNpcAI;

/**
 * Venom AI on Rune Castle.
 */
public class Venom extends AbstractNpcAI
{
	private static final int CASTLE = 8; // Rune
	
	private static final int VENOM = 29054;
	private static final int TELEPORT_CUBE = 29055;
	private static final int DUNGEON_KEEPER = 35506;
	
	private static final byte ALIVE = 0;
	private static final byte DEAD = 1;
	
	private static final int HOURS_BEFORE = 24;
	private static final long RETURN_DELAY = 3 * 3600000L; // After the siege date, for a siege that never started.
	private static final String RETURN_VAR = "VenomReturn";
	
	private static final Location[] TARGET_TELEPORTS =
	{
		new Location(12860, -49158, 976),
		new Location(14878, -51339, 1024),
		new Location(15674, -49970, 864),
		new Location(15696, -48326, 864),
		new Location(14873, -46956, 1024),
		new Location(12157, -49135, -1088),
		new Location(12875, -46392, -288),
		new Location(14087, -46706, -288),
		new Location(14086, -51593, -288),
		new Location(12864, -51898, -288),
		new Location(15538, -49153, -1056),
		new Location(17001, -49149, -1064)
	};
	
	private static final Location TRHONE = new Location(11025, -49152, -537);
	private static final Location DUNGEON = new Location(11882, -49216, -3008);
	private static final Location TELEPORT = new Location(12589, -49044, -3008);
	private static final Location CUBE = new Location(12047, -49211, -3009);
	
	private static final SkillHolder VENOM_STRIKE = new SkillHolder(4993, 1);
	private static final SkillHolder SONIC_STORM = new SkillHolder(4994, 1);
	private static final SkillHolder VENOM_TELEPORT = new SkillHolder(4995, 1);
	private static final SkillHolder RANGE_TELEPORT = new SkillHolder(4996, 1);
	
	private Npc _venom;
	private Npc _massymore;
	
	private Location _loc;
	
	private boolean _aggroMode = false;
	
	// @formatter:off
	private static final int[] TARGET_TELEPORTS_OFFSET =
	{
		650, 100, 100, 100, 100, 650, 200, 200, 200, 200, 200, 650
	};
	// @formatter:on
	
	private static List<Player> _targets = new ArrayList<>();
	
	private Venom()
	{
		addStartNpc(DUNGEON_KEEPER, TELEPORT_CUBE);
		addFirstTalkId(DUNGEON_KEEPER, TELEPORT_CUBE);
		addTalkId(DUNGEON_KEEPER, TELEPORT_CUBE);
		addSpawnId(VENOM, DUNGEON_KEEPER);
		addSpellFinishedId(VENOM);
		addAttackId(VENOM);
		addKillId(VENOM);
		addAggroRangeEnterId(VENOM);
		setCastleSiegeStartId(this::onSiegeStart, CASTLE);
		setCastleSiegeFinishId(this::onSiegeFinish, CASTLE);
		
		final long remain = GlobalVariablesManager.getInstance().getLong(RETURN_VAR, 0) - System.currentTimeMillis();
		if ((checkStatus() == DEAD) && (remain > 0))
		{
			startQuestTimer("venom_return", remain, null, null);
		}
		else
		{
			updateStatus(ALIVE);
			addSpawn(VENOM, DUNGEON, false, 0);
		}
	}
	
	/**
	 * The prison can be entered during the last day before the siege.
	 * @return {@code true} if the Dungeon Keeper lets players in
	 */
	private boolean isPrisonOpen()
	{
		final Castle castle = CastleManager.getInstance().getCastleById(CASTLE);
		final long remain = castle.getSiegeDate().getTimeInMillis() - System.currentTimeMillis();
		return !castle.getSiege().isInProgress() && (remain > 0) && (remain < (HOURS_BEFORE * 3600000L));
	}
	
	@Override
	public String onTalk(Npc npc, Player talker)
	{
		switch (npc.getId())
		{
			case TELEPORT_CUBE:
			{
				talker.teleToLocation(TeleportWhereType.TOWN);
				break;
			}
			case DUNGEON_KEEPER:
			{
				if (isPrisonOpen())
				{
					talker.teleToLocation(TELEPORT);
				}
				else
				{
					return "35506-02.html";
				}
				break;
			}
		}
		return super.onTalk(npc, talker);
	}
	
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		switch (event)
		{
			case "tower_check":
			{
				if (CastleManager.getInstance().getCastleById(CASTLE).getSiege().getControlTowerCount() <= 1)
				{
					changeLocation(MoveTo.THRONE);
					_massymore.broadcastSay(ChatType.NPC_SHOUT, NpcStringId.OH_NO_THE_DEFENSES_HAVE_FAILED_IT_IS_TOO_DANGEROUS_TO_REMAIN_INSIDE_THE_CASTLE_FLEE_EVERY_MAN_FOR_HIMSELF);
					cancelQuestTimer("tower_check", npc, null);
					startQuestTimer("raid_check", 10000, npc, null, true);
				}
				break;
			}
			case "raid_check":
			{
				if (!npc.isInsideZone(ZoneId.SIEGE) && !npc.isTeleporting())
				{
					npc.teleToLocation(_loc);
				}
				break;
			}
			case "venom_return":
			{
				// Sieges without attackers never finish, so he comes back by himself.
				if ((checkStatus() == DEAD) && !CastleManager.getInstance().getCastleById(CASTLE).getSiege().isInProgress())
				{
					updateStatus(ALIVE);
					changeLocation(MoveTo.PRISON);
				}
				break;
			}
			case "cube_despawn":
			{
				if (npc != null)
				{
					npc.deleteMe();
				}
				break;
			}
		}
		return event;
	}
	
	@Override
	public String onAggroRangeEnter(Npc npc, Player player, boolean isSummon)
	{
		if (isSummon)
		{
			return super.onAggroRangeEnter(npc, player, isSummon);
		}
		
		if (_aggroMode && (_targets.size() < 10) && (getRandom(3) < 1) && !player.isDead())
		{
			_targets.add(player);
		}
		return super.onAggroRangeEnter(npc, player, isSummon);
	}
	
	public void onSiegeStart(OnCastleSiegeStart event)
	{
		_aggroMode = true;
		if ((_venom != null) && !_venom.isDead())
		{
			_venom.setCurrentHp(_venom.getMaxHp());
			_venom.setCurrentMp(_venom.getMaxMp());
			_venom.enableSkill(VENOM_TELEPORT.getSkill());
			_venom.enableSkill(RANGE_TELEPORT.getSkill());
			startQuestTimer("tower_check", 30000, _venom, null, true);
		}
	}
	
	public void onSiegeFinish(OnCastleSiegeFinish event)
	{
		_aggroMode = false;
		cancelQuestTimer("tower_check", _venom, null);
		cancelQuestTimer("raid_check", _venom, null);
		cancelQuestTimer("venom_return", null, null);
		// If he was killed, he comes back for the next siege.
		updateStatus(ALIVE);
		changeLocation(MoveTo.PRISON);
		_venom.disableSkill(VENOM_TELEPORT.getSkill(), -1);
		_venom.disableSkill(RANGE_TELEPORT.getSkill(), -1);
	}
	
	@Override
	public String onSpellFinished(Npc npc, Player player, Skill skill)
	{
		switch (skill.getId())
		{
			case 4222:
			{
				npc.teleToLocation(_loc);
				break;
			}
			case 4995:
			{
				teleportTarget(player);
				npc.asAttackable().stopHating(player);
				break;
			}
			case 4996:
			{
				teleportTarget(player);
				npc.asAttackable().stopHating(player);
				if ((_targets != null) && !_targets.isEmpty())
				{
					for (Player target : _targets)
					{
						final long x = player.getX() - target.getX();
						final long y = player.getY() - target.getY();
						final long z = player.getZ() - target.getZ();
						final long range = 250;
						if (((x * x) + (y * y) + (z * z)) <= (range * range))
						{
							teleportTarget(target);
							npc.asAttackable().stopHating(target);
						}
					}
					_targets.clear();
				}
				break;
			}
		}
		return super.onSpellFinished(npc, player, skill);
	}
	
	@Override
	public String onSpawn(Npc npc)
	{
		switch (npc.getId())
		{
			case DUNGEON_KEEPER:
			{
				_massymore = npc;
				break;
			}
			case VENOM:
			{
				_venom = npc;
				_loc = _venom.getLocation();
				_venom.disableSkill(VENOM_TELEPORT.getSkill(), -1);
				_venom.disableSkill(RANGE_TELEPORT.getSkill(), -1);
				_venom.doRevive();
				npc.broadcastSay(ChatType.NPC_SHOUT, NpcStringId.WHO_DARES_TO_COVET_THE_THRONE_OF_OUR_CASTLE_LEAVE_IMMEDIATELY_OR_YOU_WILL_PAY_THE_PRICE_OF_YOUR_AUDACITY_WITH_YOUR_VERY_OWN_BLOOD);
				_venom.asAttackable().setCanReturnToSpawnPoint(false);
				break;
			}
		}
		return super.onSpawn(npc);
	}
	
	@Override
	public String onAttack(Npc npc, Player attacker, int damage, boolean isSummon)
	{
		final double distance = npc.calculateDistance2D(attacker);
		if (_aggroMode && (getRandom(100) < 25))
		{
			npc.setTarget(attacker);
			npc.doCast(VENOM_TELEPORT.getSkill());
		}
		else if (_aggroMode && (npc.getCurrentHp() < (npc.getMaxHp() / 3)) && (getRandom(100) < 25) && !npc.isCastingNow())
		{
			npc.setTarget(attacker);
			npc.doCast(RANGE_TELEPORT.getSkill());
		}
		else if ((distance > 300) && (getRandom(100) < 10) && !npc.isCastingNow())
		{
			npc.setTarget(attacker);
			npc.doCast(VENOM_STRIKE.getSkill());
		}
		else if ((getRandom(100) < 10) && !npc.isCastingNow())
		{
			npc.setTarget(attacker);
			npc.doCast(SONIC_STORM.getSkill());
		}
		return super.onAttack(npc, attacker, damage, isSummon);
	}
	
	@Override
	public String onKill(Npc npc, Player killer, boolean isSummon)
	{
		updateStatus(DEAD);
		final long returnTime = Math.max(CastleManager.getInstance().getCastleById(CASTLE).getSiegeDate().getTimeInMillis(), System.currentTimeMillis()) + RETURN_DELAY;
		GlobalVariablesManager.getInstance().set(RETURN_VAR, returnTime);
		startQuestTimer("venom_return", returnTime - System.currentTimeMillis(), null, null);
		npc.broadcastSay(ChatType.NPC_SHOUT, NpcStringId.IT_S_NOT_OVER_YET_IT_WON_T_BE_OVER_LIKE_THIS_NEVER);
		if (!CastleManager.getInstance().getCastleById(CASTLE).getSiege().isInProgress())
		{
			final Npc cube = addSpawn(TELEPORT_CUBE, CUBE, false, 0);
			startQuestTimer("cube_despawn", 120000, cube, null);
		}
		cancelQuestTimer("raid_check", npc, null);
		return super.onKill(npc, killer, isSummon);
	}
	
	/**
	 * Alters the Venom location
	 * @param loc enum
	 */
	private void changeLocation(MoveTo loc)
	{
		switch (loc)
		{
			case THRONE:
			{
				_venom.teleToLocation(TRHONE, false);
				break;
			}
			case PRISON:
			{
				if ((_venom == null) || _venom.isDead() || _venom.isDecayed())
				{
					_venom = addSpawn(VENOM, DUNGEON, false, 0);
				}
				else
				{
					_venom.teleToLocation(DUNGEON, false);
				}
				cancelQuestTimer("raid_check", _venom, null);
				cancelQuestTimer("tower_check", _venom, null);
				break;
			}
		}
		_loc = _venom.getLocation();
	}
	
	private void teleportTarget(Player player)
	{
		if ((player != null) && !player.isDead())
		{
			final int rnd = getRandom(11);
			player.teleToLocation(TARGET_TELEPORTS[rnd], TARGET_TELEPORTS_OFFSET[rnd]);
			player.getAI().setIntention(CtrlIntention.AI_INTENTION_IDLE);
		}
	}
	
	/**
	 * Checks if Venom is Alive or Dead
	 * @return status
	 */
	private int checkStatus()
	{
		int checkStatus = ALIVE;
		if (GlobalVariablesManager.getInstance().hasVariable("VenomStatus"))
		{
			checkStatus = GlobalVariablesManager.getInstance().getInt("VenomStatus");
		}
		else
		{
			GlobalVariablesManager.getInstance().set("VenomStatus", 0);
		}
		return checkStatus;
	}
	
	/**
	 * Update the Venom status
	 * @param status the new status. 0 = ALIVE, 1 = DEAD.
	 */
	private void updateStatus(int status)
	{
		GlobalVariablesManager.getInstance().set("VenomStatus", Integer.toString(status));
	}
	
	private enum MoveTo
	{
		THRONE,
		PRISON
	}
	
	public static void main(String[] args)
	{
		new Venom();
	}
}
