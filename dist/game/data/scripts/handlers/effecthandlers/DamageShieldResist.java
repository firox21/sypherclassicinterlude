package handlers.effecthandlers;

import org.syphercore.gameserver.model.StatSet;
import org.syphercore.gameserver.model.stats.Stat;

public class DamageShieldResist extends AbstractStatAddEffect
{
	public DamageShieldResist(StatSet params)
	{
		super(params, Stat.REFLECT_DAMAGE_PERCENT_DEFENSE);
	}
}
