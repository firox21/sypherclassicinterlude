package handlers.effecthandlers;

import org.emrgcore.gameserver.model.StatSet;
import org.emrgcore.gameserver.model.stats.Stat;

public class HealEffect extends AbstractStatEffect
{
	public HealEffect(StatSet params)
	{
		super(params, Stat.HEAL_EFFECT, Stat.HEAL_EFFECT_ADD);
	}
}
