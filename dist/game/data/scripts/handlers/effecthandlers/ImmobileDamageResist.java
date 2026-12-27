package handlers.effecthandlers;

import org.emrgcore.gameserver.model.StatSet;
import org.emrgcore.gameserver.model.stats.Stat;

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
