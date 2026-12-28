package handlers.effecthandlers;

import java.util.EnumSet;
import java.util.Set;

import org.syphercore.gameserver.model.StatSet;
import org.syphercore.gameserver.model.actor.Creature;
import org.syphercore.gameserver.model.effects.AbstractEffect;
import org.syphercore.gameserver.model.skill.Skill;
import org.syphercore.gameserver.model.stats.Stat;

public class AttackAttribute extends AbstractEffect
{
	private final double _amount;
	private final Stat _singleStat;
	private final Set<Stat> _multipleStats;
	
	public AttackAttribute(StatSet params)
	{
		_amount = params.getDouble("amount", 0);
		final String attributes = params.getString("attribute", "FIRE");
		if (attributes.contains(","))
		{
			_singleStat = null;
			_multipleStats = EnumSet.noneOf(Stat.class);
			for (String attribute : attributes.split(","))
			{
				_multipleStats.add(Stat.valueOf(attribute + "_POWER"));
			}
		}
		else
		{
			_singleStat = Stat.valueOf(attributes + "_POWER");
			_multipleStats = null;
		}
	}
	
	@Override
	public void pump(Creature effected, Skill skill)
	{
		if (_singleStat != null)
		{
			effected.getStat().mergeAdd(_singleStat, _amount);
			return;
		}
		
		for (Stat stat : _multipleStats)
		{
			effected.getStat().mergeAdd(stat, _amount);
		}
	}
}
