package handlers.effecthandlers;

import org.syphercore.gameserver.model.StatSet;
import org.syphercore.gameserver.model.stats.Stat;

public class AreaDamage extends AbstractStatAddEffect
{
	public AreaDamage(StatSet params)
	{
		super(params, Stat.DAMAGE_ZONE_VULN);
	}
}
