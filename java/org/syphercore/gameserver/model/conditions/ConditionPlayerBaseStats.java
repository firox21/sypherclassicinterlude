package org.syphercore.gameserver.model.conditions;

import org.syphercore.gameserver.model.actor.Creature;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.item.ItemTemplate;
import org.syphercore.gameserver.model.skill.Skill;
import org.syphercore.gameserver.model.stats.BaseStat;

/**
 * The Class ConditionPlayerBaseStats.
 */
public class ConditionPlayerBaseStats extends Condition
{
	private final BaseStat _stat;
	private final int _value;
	
	/**
	 * Instantiates a new condition player base stats.
	 * @param creature the player
	 * @param stat the stat
	 * @param value the value
	 */
	public ConditionPlayerBaseStats(Creature creature, BaseStat stat, int value)
	{
		super();
		_stat = stat;
		_value = value;
	}
	
	/**
	 * Test impl.
	 * @return true, if successful
	 */
	@Override
	public boolean testImpl(Creature effector, Creature effected, Skill skill, ItemTemplate item)
	{
		final Player player = effector.asPlayer();
		if (player == null)
		{
			return false;
		}
		
		switch (_stat)
		{
			case INT:
			{
				return player.getINT() >= _value;
			}
			case STR:
			{
				return player.getSTR() >= _value;
			}
			case CON:
			{
				return player.getCON() >= _value;
			}
			case DEX:
			{
				return player.getDEX() >= _value;
			}
			case MEN:
			{
				return player.getMEN() >= _value;
			}
			case WIT:
			{
				return player.getWIT() >= _value;
			}
		}
		
		return false;
	}
}
