package handlers.effecthandlers;

import org.emrgcore.gameserver.model.StatSet;
import org.emrgcore.gameserver.model.stats.Stat;

public class HpRegen extends AbstractConditionalHpEffect
{
	public HpRegen(StatSet params)
	{
		super(params, Stat.REGENERATE_HP_RATE);
	}
}
