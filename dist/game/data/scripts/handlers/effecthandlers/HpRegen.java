package handlers.effecthandlers;

import org.syphercore.gameserver.model.StatSet;
import org.syphercore.gameserver.model.stats.Stat;

public class HpRegen extends AbstractConditionalHpEffect
{
	public HpRegen(StatSet params)
	{
		super(params, Stat.REGENERATE_HP_RATE);
	}
}
