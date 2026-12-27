package handlers.effecthandlers;

import org.emrgcore.gameserver.enums.StatModifierType;
import org.emrgcore.gameserver.model.StatSet;
import org.emrgcore.gameserver.model.actor.Creature;
import org.emrgcore.gameserver.model.effects.AbstractEffect;
import org.emrgcore.gameserver.model.item.instance.Item;
import org.emrgcore.gameserver.model.skill.Skill;

/**
 * An effect that sets the current cp to the given amount.
 */
public class SetCp extends AbstractEffect
{
	private final double _amount;
	private final StatModifierType _mode;
	
	public SetCp(StatSet params)
	{
		_amount = params.getDouble("amount", 0);
		_mode = params.getEnum("mode", StatModifierType.class, StatModifierType.DIFF);
	}
	
	@Override
	public boolean isInstant()
	{
		return true;
	}
	
	@Override
	public void instant(Creature effector, Creature effected, Skill skill, Item item)
	{
		if (effected.isDead() || effected.isDoor())
		{
			return;
		}
		
		final boolean full = (_mode == StatModifierType.PER) && (_amount == 100.0);
		final double amount = full ? effected.getMaxCp() : (_mode == StatModifierType.PER) ? ((effected.getMaxCp() * _amount) / 100.0) : _amount;
		effected.setCurrentCp(amount);
	}
}
