package handlers.effecthandlers;

import org.emrgcore.gameserver.model.StatSet;
import org.emrgcore.gameserver.model.stats.Stat;

public class JewelSlot extends AbstractStatAddEffect
{
	public JewelSlot(StatSet params)
	{
		super(params, Stat.BROOCH_JEWELS);
	}
}
