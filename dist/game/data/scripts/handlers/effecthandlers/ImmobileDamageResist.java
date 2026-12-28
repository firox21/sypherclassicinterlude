package handlers.effecthandlers;

import org.syphercore.gameserver.model.StatSet;
import org.syphercore.gameserver.model.stats.Stat;

/**
 * Resist damage while immobile.
 */
public class ImmobileDamageResist extends AbstractStatPercentEffect
{
	public ImmobileDamageResist(StatSet params)
	{
		super(params, Stat.IMMOBILE_DAMAGE_RESIST);
	}
}
