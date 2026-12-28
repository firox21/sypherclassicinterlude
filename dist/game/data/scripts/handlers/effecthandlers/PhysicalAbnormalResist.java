package handlers.effecthandlers;

import org.syphercore.gameserver.model.StatSet;
import org.syphercore.gameserver.model.stats.Stat;

public class PhysicalAbnormalResist extends AbstractStatAddEffect
{
	public PhysicalAbnormalResist(StatSet params)
	{
		super(params, Stat.ABNORMAL_RESIST_PHYSICAL);
	}
}
