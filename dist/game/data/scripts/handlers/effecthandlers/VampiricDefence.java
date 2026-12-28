package handlers.effecthandlers;

import org.syphercore.gameserver.model.StatSet;
import org.syphercore.gameserver.model.stats.Stat;

public class VampiricDefence extends AbstractStatPercentEffect
{
	public VampiricDefence(StatSet params)
	{
		super(params, Stat.ABSORB_DAMAGE_DEFENCE);
	}
}
