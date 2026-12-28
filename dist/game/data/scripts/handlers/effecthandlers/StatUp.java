package handlers.effecthandlers;

import java.util.EnumSet;
import java.util.Set;

import org.syphercore.gameserver.model.StatSet;
import org.syphercore.gameserver.model.actor.Creature;
import org.syphercore.gameserver.model.effects.AbstractEffect;
import org.syphercore.gameserver.model.skill.Skill;
import org.syphercore.gameserver.model.stats.Stat;

public class StatUp extends AbstractEffect
{
	private final double _amount;
	private final Stat _singleStat;
	private final Set<Stat> _multipleStats;
	
	public StatUp(StatSet params)
	{
		_amount = params.getDouble("amount", 0);
		final String stats = params.getString("stat", "STR");
		if (stats.contains(","))
		{
			_singleStat = null;
			_multipleStats = EnumSet.noneOf(Stat.class);
			for (String stat : stats.split(","))
			{
				_multipleStats.add(Stat.valueOf("STAT_" + stat));
			}
		}
		else
		{
			_singleStat = Stat.valueOf("STAT_" + stats);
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
