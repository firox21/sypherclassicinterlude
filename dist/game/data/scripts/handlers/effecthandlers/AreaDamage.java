package handlers.effecthandlers;

import org.emrgcore.gameserver.model.StatSet;
import org.emrgcore.gameserver.model.stats.Stat;

public class AreaDamage extends AbstractStatAddEffect
{
	public AreaDamage(StatSet params)
	{
		super(params, Stat.DAMAGE_ZONE_VULN);
	}
}
