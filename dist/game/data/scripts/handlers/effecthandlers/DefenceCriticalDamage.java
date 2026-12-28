package handlers.effecthandlers;

import org.syphercore.gameserver.model.StatSet;
import org.syphercore.gameserver.model.stats.Stat;

public class DefenceCriticalDamage extends AbstractStatEffect
{
	public DefenceCriticalDamage(StatSet params)
	{
		super(params, Stat.DEFENCE_CRITICAL_DAMAGE, Stat.DEFENCE_CRITICAL_DAMAGE_ADD);
	}
}
