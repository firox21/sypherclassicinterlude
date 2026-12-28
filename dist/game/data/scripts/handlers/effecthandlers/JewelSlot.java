package handlers.effecthandlers;

import org.syphercore.gameserver.model.StatSet;
import org.syphercore.gameserver.model.stats.Stat;

public class JewelSlot extends AbstractStatAddEffect
{
	public JewelSlot(StatSet params)
	{
		super(params, Stat.BROOCH_JEWELS);
	}
}
