package handlers.effecthandlers;

import org.syphercore.gameserver.model.StatSet;
import org.syphercore.gameserver.model.stats.Stat;

public class ManaCharge extends AbstractStatAddEffect
{
	public ManaCharge(StatSet params)
	{
		super(params, Stat.MANA_CHARGE);
	}
}
