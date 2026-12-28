package handlers.effecthandlers;

import org.syphercore.gameserver.model.StatSet;
import org.syphercore.gameserver.model.stats.Stat;

public class TransferDamageToSummon extends AbstractStatAddEffect
{
	public TransferDamageToSummon(StatSet params)
	{
		super(params, Stat.TRANSFER_DAMAGE_SUMMON_PERCENT);
	}
}
