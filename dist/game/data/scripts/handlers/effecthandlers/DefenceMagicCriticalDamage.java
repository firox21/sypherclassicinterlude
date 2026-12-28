package handlers.effecthandlers;

import org.syphercore.gameserver.model.StatSet;
import org.syphercore.gameserver.model.stats.Stat;

public class DefenceMagicCriticalDamage extends AbstractStatEffect
{
	public DefenceMagicCriticalDamage(StatSet params)
	{
		super(params, Stat.DEFENCE_MAGIC_CRITICAL_DAMAGE, Stat.DEFENCE_MAGIC_CRITICAL_DAMAGE_ADD);
	}
}
