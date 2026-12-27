package handlers.effecthandlers;

import org.emrgcore.gameserver.model.StatSet;
import org.emrgcore.gameserver.model.stats.Stat;

public class RealDamageResist extends AbstractStatPercentEffect
{
	public RealDamageResist(StatSet params)
	{
		super(params, Stat.REAL_DAMAGE_RESIST);
	}
}
