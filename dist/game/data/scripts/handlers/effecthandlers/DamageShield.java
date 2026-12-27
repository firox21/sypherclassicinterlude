package handlers.effecthandlers;

import org.emrgcore.gameserver.model.StatSet;
import org.emrgcore.gameserver.model.stats.Stat;

public class DamageShield extends AbstractStatAddEffect
{
	public DamageShield(StatSet params)
	{
		super(params, Stat.REFLECT_DAMAGE_PERCENT);
	}
}
