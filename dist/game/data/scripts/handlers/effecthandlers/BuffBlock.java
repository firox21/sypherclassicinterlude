package handlers.effecthandlers;

import org.syphercore.gameserver.model.StatSet;
import org.syphercore.gameserver.model.effects.AbstractEffect;
import org.syphercore.gameserver.model.effects.EffectFlag;

/**
 * Effect that blocks all incoming debuffs.
 */
public class BuffBlock extends AbstractEffect
{
	public BuffBlock(StatSet params)
	{
	}
	
	@Override
	public long getEffectFlags()
	{
		return EffectFlag.BUFF_BLOCK.getMask();
	}
}
