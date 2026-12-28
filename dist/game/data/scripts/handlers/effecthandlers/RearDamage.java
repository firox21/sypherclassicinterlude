package handlers.effecthandlers;

import org.syphercore.gameserver.model.StatSet;
import org.syphercore.gameserver.model.stats.Stat;

public class RearDamage extends AbstractStatPercentEffect
{
	public RearDamage(StatSet params)
	{
		super(params, Stat.REAR_DAMAGE_RATE);
	}
}
