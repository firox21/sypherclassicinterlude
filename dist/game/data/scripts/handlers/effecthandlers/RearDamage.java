package handlers.effecthandlers;

import org.emrgcore.gameserver.model.StatSet;
import org.emrgcore.gameserver.model.stats.Stat;

public class RearDamage extends AbstractStatPercentEffect
{
	public RearDamage(StatSet params)
	{
		super(params, Stat.REAR_DAMAGE_RATE);
	}
}
