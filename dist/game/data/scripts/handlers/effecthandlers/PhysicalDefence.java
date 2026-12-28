package handlers.effecthandlers;

import org.syphercore.gameserver.model.StatSet;
import org.syphercore.gameserver.model.stats.Stat;

public class PhysicalDefence extends AbstractConditionalHpEffect
{
	public PhysicalDefence(StatSet params)
	{
		super(params, Stat.PHYSICAL_DEFENCE);
	}
}
