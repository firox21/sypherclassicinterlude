package org.syphercore.gameserver.model.conditions;

import org.syphercore.gameserver.enums.PlayerCondOverride;
import org.syphercore.gameserver.instancemanager.GrandBossManager;
import org.syphercore.gameserver.model.actor.Creature;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.item.ItemTemplate;
import org.syphercore.gameserver.model.skill.Skill;

/**
 * Player Can Escape condition implementation.
 */
public class ConditionPlayerCanEscape extends Condition
{
	private final boolean _value;
	
	public ConditionPlayerCanEscape(boolean value)
	{
		_value = value;
	}
	
	@Override
	public boolean testImpl(Creature effector, Creature effected, Skill skill, ItemTemplate item)
	{
		boolean canTeleport = true;
		final Player player = effector.asPlayer();
		if (player == null)
		{
			canTeleport = false;
		}
		else if (player.isInDuel())
		{
			canTeleport = false;
		}
		else if (player.isControlBlocked())
		{
			canTeleport = false;
		}
		else if (player.isCombatFlagEquipped())
		{
			canTeleport = false;
		}
		else if (player.isFlying() || player.isFlyingMounted())
		{
			canTeleport = false;
		}
		else if (player.isInOlympiadMode())
		{
			canTeleport = false;
		}
		else if (player.isOnEvent())
		{
			canTeleport = false;
		}
		else if ((GrandBossManager.getInstance().getZone(player) != null) && !player.canOverrideCond(PlayerCondOverride.SKILL_CONDITIONS))
		{
			canTeleport = false;
		}
		return _value == canTeleport;
	}
}