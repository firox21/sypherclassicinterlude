package handlers.effecthandlers;

import org.emrgcore.gameserver.model.StatSet;
import org.emrgcore.gameserver.model.stats.Stat;

public class MagicalAbnormalResist extends AbstractStatAddEffect
{
	public MagicalAbnormalResist(StatSet params)
	{
		super(params, Stat.ABNORMAL_RESIST_MAGICAL);
	}
}
