package handlers.effecthandlers;

import org.emrgcore.gameserver.model.StatSet;
import org.emrgcore.gameserver.model.stats.Stat;

public class MagicalDefence extends AbstractStatEffect
{
	public MagicalDefence(StatSet params)
	{
		super(params, Stat.MAGICAL_DEFENCE);
	}
}
