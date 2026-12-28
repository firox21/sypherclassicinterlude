package ai.others.SpecialBoss;

import org.syphercore.Config;
import org.syphercore.commons.util.Rnd;
import org.syphercore.gameserver.instancemanager.SpecialBossManager;
import org.syphercore.gameserver.model.Party;
import org.syphercore.gameserver.model.actor.Npc;
import org.syphercore.gameserver.model.actor.Player;

import ai.AbstractNpcAI;

public class SpecialBoss extends AbstractNpcAI
{
	private static final int[] BOSS_IDS =
	{
		25305,
		25315,
		25319,
		25450
	};

	private static final int[][] BONUS_DROPS =
	{
		{
			8762,
			2,
			6,
			75
		},
		{
			8742,
			3,
			8,
			65
		},
		{
			6622,
			1,
			2,
			35
		},
		{
			959,
			1,
			3,
			55
		},
		{
			960,
			1,
			2,
			40
		},
		{
			729,
			2,
			5,
			50
		},
		{
			730,
			2,
			5,
			50
		}
	};

	private static final int[] GRADE_ITEMS =
	{
		6364,
		6365,
		6366,
		6367,
		6369,
		6370,
		6371,
		6372
	};

	private SpecialBoss()
	{
		addAttackId(BOSS_IDS);
		addKillId(BOSS_IDS);
	}

	@Override
	public String onAttack(Npc npc, Player attacker, int damage, boolean isSummon)
	{
		if ((attacker != null) && SpecialBossManager.getInstance().isSpecialBoss(npc.getId()))
		{
			refreshPvPFlag(attacker);
		}
		return super.onAttack(npc, attacker, damage, isSummon);
	}

	@Override
	public String onKill(Npc npc, Player killer, boolean isSummon)
	{
		if ((killer != null) && killer.isOnline() && SpecialBossManager.getInstance().isSpecialBoss(npc.getId()))
		{
			grantBonusDrops(killer);
		}
		return super.onKill(npc, killer, isSummon);
	}

	private void refreshPvPFlag(final Player player)
	{
		player.setPvpFlagLasts(System.currentTimeMillis() + Config.PVP_NORMAL_TIME);
		if (player.getPvpFlag() == 0)
		{
			player.startPvPFlag();
		}
		else if (player.getPvpFlag() != 1)
		{
			player.updatePvPFlag(1);
		}
	}

	private void grantBonusDrops(final Player killer)
	{
		for (final int[] drop : BONUS_DROPS)
		{
			if (Rnd.get(100) < drop[3])
			{
				final int count = Rnd.get(drop[1], drop[2]);
				killer.addItem("SpecialBoss", drop[0], count, null, true);
			}
		}
		if (Rnd.get(100) < 25)
		{
			final int itemId = GRADE_ITEMS[Rnd.get(GRADE_ITEMS.length)];
			killer.addItem("SpecialBoss", itemId, 1, null, true);
		}
		final Party party = killer.getParty();
		if (party != null)
		{
			for (final Player member : party.getMembers())
			{
				if ((member != killer) && member.isInsideRadius3D(killer, 2000))
				{
					for (final int[] drop : BONUS_DROPS)
					{
						if (Rnd.get(100) < (drop[3] / 2))
						{
							member.addItem("SpecialBoss", drop[0], Rnd.get(drop[1], drop[2]), null, true);
						}
					}
				}
			}
		}
	}

	public static void main(String[] args)
	{
		new SpecialBoss();
	}
}
