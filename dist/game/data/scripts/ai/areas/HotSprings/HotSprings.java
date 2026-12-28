package ai.areas.HotSprings;

import org.syphercore.gameserver.ai.CtrlIntention;
import org.syphercore.gameserver.geoengine.GeoEngine;
import org.syphercore.gameserver.model.World;
import org.syphercore.gameserver.model.actor.Attackable;
import org.syphercore.gameserver.model.actor.Creature;
import org.syphercore.gameserver.model.actor.Npc;
import org.syphercore.gameserver.model.actor.Playable;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.skill.BuffInfo;
import org.syphercore.gameserver.model.skill.Skill;
import org.syphercore.gameserver.model.skill.SkillCaster;
import org.syphercore.gameserver.data.xml.SkillData;

import ai.AbstractNpcAI;

/**
 * Hot Springs AI.
 * 
 * @updated by THEWIZARDLIZ
 */
public class HotSprings extends AbstractNpcAI {
	// NPCs
	private static final int[] AGGRESSIVE_HOT_SPRINGS =
	{
		21314, // Hot Springs Bandersnatchling
		21316, // Hot Springs Flava
		21317, // Hot Springs Atroxspawn
		21319, // Hot Springs Nepenthes
		21321, // Hot Springs Atrox
		21322, // Hot Springs Bandersnatch
	};
	private static final int BANDERSNATCHLING = 21314;
	private static final int FLAVA = 21316;
	private static final int ATROXSPAWN = 21317;
	private static final int NEPENTHES = 21319;
	private static final int ATROX = 21321;
	private static final int BANDERSNATCH = 21322;
	// Skills
	private static final int RHEUMATISM = 4551;
	private static final int CHOLERA = 4552;
	private static final int FLU = 4553;
	private static final int MALARIA = 4554;
	// Misc
	private static final int MALARIA_CHANCE = 7;
	private static final int DISEASE_CHANCE = 10;
	private static final String AGGRESSION_SCAN = "AGGRESSION_SCAN";
	private static final int AGGRESSION_SCAN_DELAY = 3000;

	private HotSprings() {
		addAttackId(BANDERSNATCHLING, FLAVA, ATROXSPAWN, NEPENTHES, ATROX, BANDERSNATCH);
		addCreatureSeeId(AGGRESSIVE_HOT_SPRINGS);
		addSpawnId(AGGRESSIVE_HOT_SPRINGS);
		addKillId(AGGRESSIVE_HOT_SPRINGS);
	}

	@Override
	public String onAttack(final Npc npc, final Player attacker, final int damage, final boolean isSummon) {
		if (getRandom(100) < MALARIA_CHANCE) {
			tryToInfect(npc, attacker, MALARIA);
			return super.onAttack(npc, attacker, damage, isSummon);
		}
		else if (getRandom(100) < DISEASE_CHANCE) {
			final int debuff = switch (npc.getId()) {
				case BANDERSNATCHLING, ATROX -> RHEUMATISM;
				case FLAVA, NEPENTHES -> CHOLERA;
				case ATROXSPAWN, BANDERSNATCH -> FLU;
				default -> 0;
			};
			if (debuff != 0)
				tryToInfect(npc, attacker, debuff);
		}
		return super.onAttack(npc, attacker, damage, isSummon);
	}

	@Override
	public String onCreatureSee(Npc npc, Creature creature) {
		if (creature.isPlayable()) {
			tryAggro(npc.asAttackable(), creature.asPlayable());
		}
		return super.onCreatureSee(npc, creature);
	}

	@Override
	public String onSpawn(Npc npc) {
		scanForAggro(npc);
		startQuestTimer(AGGRESSION_SCAN, AGGRESSION_SCAN_DELAY, npc, null, true);
		return super.onSpawn(npc);
	}

	@Override
	public String onKill(Npc npc, Player killer, boolean isSummon) {
		cancelQuestTimer(AGGRESSION_SCAN, npc, null);
		return super.onKill(npc, killer, isSummon);
	}

	@Override
	public String onEvent(String event, Npc npc, Player player) {
		if (AGGRESSION_SCAN.equals(event) && (npc != null) && !npc.isDead()) {
			scanForAggro(npc);
		}
		return super.onEvent(event, npc, player);
	}

	private void scanForAggro(Npc npc) {
		final Attackable mob = npc.asAttackable();
		World.getInstance().forEachVisibleObjectInRange(npc, Playable.class, npc.getAggroRange(), target -> tryAggro(mob, target));
	}

	private void tryAggro(Attackable mob, Playable target) {
		if ((mob == null) || mob.isDead() || !canAttack(mob, target)) {
			return;
		}

		if (mob.getHating(target) > 0) {
			if (mob.getAI().getIntention() != CtrlIntention.AI_INTENTION_ATTACK) {
				addAttackPlayerDesire(mob, target);
			}
			return;
		}

		if (mob.getAI().getIntention() == CtrlIntention.AI_INTENTION_ATTACK) {
			return;
		}

		addAttackPlayerDesire(mob, target);
	}

	private boolean canAttack(Attackable mob, Playable target) {
		if ((target == null) || target.isDead() || target.isInvul()) {
			return false;
		}

		final Player player = getPlayer(target);
		if ((player == null) || !player.getAccessLevel().canTakeAggro() || player.isRecentFakeDeath()) {
			return false;
		}

		return target.isAutoAttackable(mob) && GeoEngine.getInstance().canSeeTarget(mob, target);
	}

	private Player getPlayer(Playable playable) {
		if (playable.isPlayer()) {
			return playable.asPlayer();
		}

		final Creature summoner = playable.getSummoner();
		return ((summoner != null) && summoner.isPlayer()) ? summoner.asPlayer() : null;
	}

	private static void tryToInfect(final Npc npc, final Creature creature, final int diseaseId) {
		final BuffInfo info = creature.getEffectList().getBuffInfoBySkillId(diseaseId);
		final int skillLevel = info == null ? 1 : info.getSkill().getLevel() < 10 ? info.getSkill().getLevel() + 1 : 10;
		final Skill skill = SkillData.getInstance().getSkill(diseaseId, skillLevel);
		if (skill == null || !SkillCaster.checkUseConditions(npc, skill))
			return;
		// npc.setTarget(creature);
		// npc.doCast(skill);
		// i cant believe im doing this LOL
		skill.applyEffects(creature, creature);
	}

	public static void main(final String[] args) {
		new HotSprings();
	}
}
