package handlers.effecthandlers;

import org.emrgcore.gameserver.model.StatSet;
import org.emrgcore.gameserver.model.stats.Stat;

public class CounterPhysicalSkill extends AbstractStatAddEffect
{
	public CounterPhysicalSkill(StatSet params)
	{
		super(params, Stat.VENGEANCE_SKILL_PHYSICAL_DAMAGE);
	}
}
