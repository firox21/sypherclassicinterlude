package handlers.effecthandlers;

import org.syphercore.gameserver.model.StatSet;
import org.syphercore.gameserver.model.stats.Stat;

public class MagicalEvasion extends AbstractStatEffect
{
	public MagicalEvasion(StatSet params)
	{
		super(params, Stat.MAGIC_EVASION_RATE);
	}
}
