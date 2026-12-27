package handlers.effecthandlers;

import org.emrgcore.gameserver.model.StatSet;
import org.emrgcore.gameserver.model.stats.Stat;

public class MagicalEvasion extends AbstractStatEffect
{
	public MagicalEvasion(StatSet params)
	{
		super(params, Stat.MAGIC_EVASION_RATE);
	}
}
