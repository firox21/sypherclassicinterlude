package handlers.effecthandlers;

import org.emrgcore.gameserver.model.StatSet;
import org.emrgcore.gameserver.model.stats.Stat;

public class ShieldDefence extends AbstractStatEffect
{
	public ShieldDefence(StatSet params)
	{
		super(params, Stat.SHIELD_DEFENCE);
	}
}
