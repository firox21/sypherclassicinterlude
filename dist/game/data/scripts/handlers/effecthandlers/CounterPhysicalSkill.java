package handlers.effecthandlers;

import org.syphercore.gameserver.model.StatSet;
import org.syphercore.gameserver.model.stats.Stat;

public class CounterPhysicalSkill extends AbstractStatAddEffect
{
	public CounterPhysicalSkill(StatSet params)
	{
		super(params, Stat.VENGEANCE_SKILL_PHYSICAL_DAMAGE);
	}
}
