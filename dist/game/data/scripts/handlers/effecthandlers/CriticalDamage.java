package handlers.effecthandlers;

import org.syphercore.gameserver.model.StatSet;
import org.syphercore.gameserver.model.stats.Stat;

public class CriticalDamage extends AbstractStatEffect
{
	public CriticalDamage(StatSet params)
	{
		super(params, Stat.CRITICAL_DAMAGE, Stat.CRITICAL_DAMAGE_ADD);
	}
}
