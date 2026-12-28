package handlers.effecthandlers;

import org.syphercore.gameserver.model.StatSet;
import org.syphercore.gameserver.model.effects.AbstractEffect;
import org.syphercore.gameserver.model.effects.EffectFlag;

/**
 * Block Resurrection effect implementation.
 */
public class BlockResurrection extends AbstractEffect
{
	public BlockResurrection(StatSet params)
	{
	}
	
	@Override
	public long getEffectFlags()
	{
		return EffectFlag.BLOCK_RESURRECTION.getMask();
	}
}