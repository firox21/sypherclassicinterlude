package handlers.effecthandlers;

import org.emrgcore.gameserver.model.StatSet;
import org.emrgcore.gameserver.model.stats.Stat;

public class DefenceCriticalDamage extends AbstractStatEffect
{
	public DefenceCriticalDamage(StatSet params)
	{
		super(params, Stat.DEFENCE_CRITICAL_DAMAGE, Stat.DEFENCE_CRITICAL_DAMAGE_ADD);
	}
}
