package handlers.effecthandlers;

import org.emrgcore.gameserver.model.StatSet;
import org.emrgcore.gameserver.model.stats.Stat;

public class TransferDamageToSummon extends AbstractStatAddEffect
{
	public TransferDamageToSummon(StatSet params)
	{
		super(params, Stat.TRANSFER_DAMAGE_SUMMON_PERCENT);
	}
}
