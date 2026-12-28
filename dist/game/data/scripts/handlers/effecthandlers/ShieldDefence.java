package handlers.effecthandlers;

import org.syphercore.gameserver.model.StatSet;
import org.syphercore.gameserver.model.stats.Stat;

public class ShieldDefence extends AbstractStatEffect
{
	public ShieldDefence(StatSet params)
	{
		super(params, Stat.SHIELD_DEFENCE);
	}
}
