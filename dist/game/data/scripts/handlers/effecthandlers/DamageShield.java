package handlers.effecthandlers;

import org.syphercore.gameserver.model.StatSet;
import org.syphercore.gameserver.model.stats.Stat;

public class DamageShield extends AbstractStatAddEffect
{
	public DamageShield(StatSet params)
	{
		super(params, Stat.REFLECT_DAMAGE_PERCENT);
	}
}
