package handlers.effecthandlers;

import org.emrgcore.gameserver.model.StatSet;
import org.emrgcore.gameserver.model.stats.Stat;

public class ManaCharge extends AbstractStatAddEffect
{
	public ManaCharge(StatSet params)
	{
		super(params, Stat.MANA_CHARGE);
	}
}
