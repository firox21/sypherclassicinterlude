package handlers.effecthandlers;

import org.emrgcore.gameserver.model.StatSet;
import org.emrgcore.gameserver.model.stats.Stat;

public class PhysicalEvasion extends AbstractConditionalHpEffect
{
	public PhysicalEvasion(StatSet params)
	{
		super(params, Stat.EVASION_RATE);
	}
}
