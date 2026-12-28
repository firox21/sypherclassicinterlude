package handlers.effecthandlers;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.syphercore.gameserver.enums.StatModifierType;
import org.syphercore.gameserver.model.StatSet;
import org.syphercore.gameserver.model.actor.Creature;
import org.syphercore.gameserver.model.effects.AbstractEffect;
import org.syphercore.gameserver.model.skill.Skill;
import org.syphercore.gameserver.model.stats.Stat;

public class StatAddForLevel extends AbstractEffect
{
	private final Stat _stat;
	private final Map<Integer, Double> _values;
	
	public StatAddForLevel(StatSet params)
	{
		_stat = params.getEnum("stat", Stat.class);
		
		final List<Integer> amount = params.getIntegerList("amount");
		_values = new HashMap<>(amount.size());
		int index = 0;
		for (Integer level : params.getIntegerList("level"))
		{
			_values.put(level, Double.valueOf(amount.get(index++)));
		}
		
		if (params.getEnum("mode", StatModifierType.class, StatModifierType.DIFF) != StatModifierType.DIFF)
		{
			throw new IllegalArgumentException(getClass().getSimpleName() + " can only use DIFF mode.");
		}
	}
	
	@Override
	public void pump(Creature effected, Skill skill)
	{
		final Double amount = _values.get(effected.getLevel());
		if (amount != null)
		{
			effected.getStat().mergeAdd(_stat, amount);
		}
	}
}
