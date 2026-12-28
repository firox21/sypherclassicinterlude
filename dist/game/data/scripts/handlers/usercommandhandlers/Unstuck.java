package handlers.usercommandhandlers;

import static org.syphercore.gameserver.ai.CtrlIntention.AI_INTENTION_ACTIVE;

import org.syphercore.Config;
import org.syphercore.commons.threads.ThreadPool;
import org.syphercore.gameserver.data.xml.SkillData;
import org.syphercore.gameserver.handler.IUserCommandHandler;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.skill.Skill;
import org.syphercore.gameserver.model.skill.SkillCaster;
import org.syphercore.gameserver.model.skill.SkillCastingType;
import org.syphercore.gameserver.network.SystemMessageId;
import org.syphercore.gameserver.network.serverpackets.ActionFailed;
import org.syphercore.gameserver.network.serverpackets.PlaySound;

/**
 * Unstuck user command.
 */
public class Unstuck implements IUserCommandHandler {
	private static final int[] COMMAND_IDS = {
		52
	};

	public @Override final boolean useUserCommand(final int id, final Player player) {
		if (player.isJailed()) {
			player.sendMessage("You cannot use this function while you are jailed.");
			return false;
		}
		if (Config.FACTION_SYSTEM_ENABLED && !player.isGood() && !player.isEvil()) {
			player.sendMessage("You cannot use this function while you are neutral.");
			return false;
		}
		final int unstuckTimer = player.getAccessLevel().isGm() ? 1000 : Config.UNSTUCK_INTERVAL * 1000;
		if (player.isInOlympiadMode()) {
			player.sendPacket(SystemMessageId.YOU_CANNOT_USE_THAT_SKILL_IN_A_OLYMPIAD_MATCH);
			return false;
		}
		if (player.isCastingNow(SkillCaster::isAnyNormalType) || player.isMovementDisabled() || player.isMuted() || player.isAlikeDead() || player.inObserverMode() || player.isCombatFlagEquipped())
			return false;
		final Skill escape = SkillData.getInstance().getSkill(2099, 1); // 5 minutes escape
		final Skill gmEscape = SkillData.getInstance().getSkill(2100, 1); // 1 second escape
		if (player.getAccessLevel().isGm()) {
			if (gmEscape != null) {
				player.doCast(gmEscape);
				return true;
			}
			player.sendMessage("You use Escape: 1 second.");
		}
		else if (Config.UNSTUCK_INTERVAL == 300 && escape != null) {
			// If unstuck is default (5min), send sound and system message.
			player.sendPacket(new PlaySound("systemmsg_eu.809"));
			player.sendPacket(SystemMessageId.YOU_ARE_STUCK_YOU_WILL_BE_TRANSPORTED_TO_THE_NEAREST_VILLAGE_IN_FIVE_MINUTES);
			player.doCast(escape);
			return true;
		}
		else {
			final SkillCaster skillCaster = SkillCaster.castSkill(player, player.getTarget(), escape, null, SkillCastingType.NORMAL, false, false, unstuckTimer);
			if (skillCaster == null) {
				player.sendPacket(ActionFailed.get(SkillCastingType.NORMAL));
				player.getAI().setIntention(AI_INTENTION_ACTIVE);
				return false;
			}
		}
		ThreadPool.schedule(new EscapeFinalizer(player), unstuckTimer);
		return true;
	}

	private static class EscapeFinalizer implements Runnable {
		private final Player _player;

		protected EscapeFinalizer(final Player player) {
			_player = player;
		}

		public @Override void run() {
			if (_player.isDead())
				return;
			_player.setIn7sDungeon(false);
		}
	}

	public @Override final int[] getUserCommandList() {
		return COMMAND_IDS;
	}
}