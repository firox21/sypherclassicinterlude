package handlers.effecthandlers;

import org.syphercore.gameserver.model.StatSet;
import org.syphercore.gameserver.model.stats.Stat;

public class MpShield extends AbstractStatAddEffect
{
	public MpShield(StatSet params)
	{
		super(params, Stat.MANA_SHIELD_PERCENT);
	}
}
