package handlers.effecthandlers;

import org.syphercore.gameserver.model.StatSet;
import org.syphercore.gameserver.model.stats.Stat;

public class PhysicalEvasion extends AbstractConditionalHpEffect
{
	public PhysicalEvasion(StatSet params)
	{
		super(params, Stat.EVASION_RATE);
	}
}
