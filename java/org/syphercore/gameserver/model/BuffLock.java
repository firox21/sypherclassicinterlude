package org.syphercore.gameserver.model;

import org.syphercore.gameserver.model.actor.Creature;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.skill.Skill;

/**
 * The lock button on the client's buff bar: decides whose buffs the player receives.<br>
 * The state is shown as an icon below the buffs (see AbnormalStatusUpdate). The icon is not a real buff: it takes no buff slot and cannot be dispelled, and the state is kept after death and relog.
 */
public enum BuffLock
{
	OFF(0, "Buff Block Disabled."),
	SELF(55901, "Buff Block Enabled (Available only self)."),
	FRIENDS(55902, "Buff Block Enabled (Available only self, party, clan and alliance).");
	
	private static final String VARIABLE = "BUFF_LOCK";
	private static final BuffLock[] STATES = values();
	
	private final int _iconSkillId;
	private final String _message;
	
	BuffLock(int iconSkillId, String message)
	{
		_iconSkillId = iconSkillId;
		_message = message;
	}
	
	/** @return the client skill that shows this state below the buffs, 0 for none. It exists only in the client files. */
	public int getIconSkillId()
	{
		return _iconSkillId;
	}
	
	public static BuffLock of(Player player)
	{
		return STATES[Math.clamp(player.getVariables().getInt(VARIABLE, 0), 0, STATES.length - 1)];
	}
	
	/** A click on the button: self only, then party, clan and alliance, then off. */
	public static void next(Player player)
	{
		final BuffLock lock = STATES[(of(player).ordinal() + 1) % STATES.length];
		player.getVariables().set(VARIABLE, lock.ordinal());
		player.sendMessage(lock._message);
		player.updateEffectIcons();
	}
	
	/**
	 * @return {@code true} if the lock of the target refuses this buff. Debuffs, heals and the buffs of NPCs are never refused.
	 */
	public static boolean isRefused(Creature effector, Creature effected, Skill skill)
	{
		if ((effector == null) || (effector == effected) || !effected.isPlayer() || skill.isDebuff() || skill.isBad())
		{
			return false;
		}
		
		// The owner, when a summon or cubic gives the buff.
		final Player caster = effector.asPlayer();
		final Player target = effected.asPlayer();
		if ((caster == null) || (caster == target))
		{
			return false;
		}
		
		return switch (of(target))
		{
			case OFF -> false;
			case SELF -> true;
			case FRIENDS -> !target.isInPartyWith(caster) && !target.isInCommandChannelWith(caster) && !target.isInClanWith(caster) && !target.isInAllyWith(caster);
		};
	}
}
