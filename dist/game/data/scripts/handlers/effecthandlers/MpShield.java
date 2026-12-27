package handlers.effecthandlers;

import org.emrgcore.gameserver.model.StatSet;
import org.emrgcore.gameserver.model.stats.Stat;

public class MpShield extends AbstractStatAddEffect
{
	public MpShield(StatSet params)
	{
		super(params, Stat.MANA_SHIELD_PERCENT);
	}
}
