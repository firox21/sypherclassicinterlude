package handlers.effecthandlers;

import org.emrgcore.gameserver.model.StatSet;
import org.emrgcore.gameserver.model.stats.Stat;

/**
 * Bonus damage to immobile targets.
 */
public class ImmobileDamageBonus extends AbstractStatPercentEffect
{
	public ImmobileDamageBonus(StatSet params)
	{
		super(params, Stat.IMMOBILE_DAMAGE_BONUS);
	}
}
