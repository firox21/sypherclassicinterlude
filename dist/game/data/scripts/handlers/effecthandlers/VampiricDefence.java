package handlers.effecthandlers;

import org.emrgcore.gameserver.model.StatSet;
import org.emrgcore.gameserver.model.stats.Stat;

public class VampiricDefence extends AbstractStatPercentEffect
{
	public VampiricDefence(StatSet params)
	{
		super(params, Stat.ABSORB_DAMAGE_DEFENCE);
	}
}
