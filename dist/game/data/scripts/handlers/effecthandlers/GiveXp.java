package handlers.effecthandlers;

import org.emrgcore.gameserver.model.StatSet;
import org.emrgcore.gameserver.model.actor.Creature;
import org.emrgcore.gameserver.model.actor.Player;
import org.emrgcore.gameserver.model.effects.AbstractEffect;
import org.emrgcore.gameserver.model.item.instance.Item;
import org.emrgcore.gameserver.model.skill.Skill;

/**
 * Give XP effect implementation.
 */
public class GiveXp extends AbstractEffect
{
	private final long _xp;
	private final int _level;
	private final double _percentage;
	
	public GiveXp(StatSet params)
	{
		_xp = params.getLong("xp", 0);
		_level = params.getInt("level", 0);
		_percentage = params.getDouble("percentage", 0);
	}
	
	@Override
	public boolean isInstant()
	{
		return true;
	}
	
	@Override
	public void instant(Creature effector, Creature effected, Skill skill, Item item)
	{
		if (!effector.isPlayer() || !effected.isPlayer() || effected.isAlikeDead())
		{
			return;
		}
		
		final Player player = effector.asPlayer();
		final double amount;
		if (player.getLevel() < _level)
		{
			amount = (_xp / 100.0) * _percentage;
		}
		else
		{
			amount = _xp;
		}
		
		player.addExpAndSp(amount, 0);
	}
}