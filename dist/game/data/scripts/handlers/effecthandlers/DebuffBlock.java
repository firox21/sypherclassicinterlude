package handlers.effecthandlers;

import org.syphercore.gameserver.model.StatSet;
import org.syphercore.gameserver.model.effects.AbstractEffect;
import org.syphercore.gameserver.model.effects.EffectFlag;

/**
 * Effect that blocks all incoming debuffs.
 */
public class DebuffBlock extends AbstractEffect
{
	public DebuffBlock(StatSet params)
	{
	}
	
	@Override
	public long getEffectFlags()
	{
		return EffectFlag.DEBUFF_BLOCK.getMask();
	}
}
