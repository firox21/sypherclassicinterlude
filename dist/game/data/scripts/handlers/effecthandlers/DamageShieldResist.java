package handlers.effecthandlers;

import org.emrgcore.gameserver.model.StatSet;
import org.emrgcore.gameserver.model.stats.Stat;

public class DamageShieldResist extends AbstractStatAddEffect
{
	public DamageShieldResist(StatSet params)
	{
		super(params, Stat.REFLECT_DAMAGE_PERCENT_DEFENSE);
	}
}
