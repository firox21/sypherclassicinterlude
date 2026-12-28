package handlers.effecthandlers;

import org.syphercore.gameserver.model.StatSet;
import org.syphercore.gameserver.model.stats.Stat;

public class MagicalDefence extends AbstractStatEffect
{
	public MagicalDefence(StatSet params)
	{
		super(params, Stat.MAGICAL_DEFENCE);
	}
}
