package handlers.effecthandlers;

import org.emrgcore.gameserver.model.StatSet;
import org.emrgcore.gameserver.model.stats.Stat;

public class PhysicalDefence extends AbstractConditionalHpEffect
{
	public PhysicalDefence(StatSet params)
	{
		super(params, Stat.PHYSICAL_DEFENCE);
	}
}
