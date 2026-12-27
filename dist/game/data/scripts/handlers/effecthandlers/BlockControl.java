package handlers.effecthandlers;

import org.emrgcore.gameserver.model.StatSet;
import org.emrgcore.gameserver.model.effects.AbstractEffect;
import org.emrgcore.gameserver.model.effects.EffectFlag;
import org.emrgcore.gameserver.model.effects.EffectType;

/**
 * An effect that blocks the player (NPC?) control.<br>
 * It prevents moving, casting, social actions, etc.
 */
public class BlockControl extends AbstractEffect
{
	public BlockControl(StatSet params)
	{
	}
	
	@Override
	public long getEffectFlags()
	{
		return EffectFlag.BLOCK_CONTROL.getMask();
	}
	
	@Override
	public EffectType getEffectType()
	{
		return EffectType.BLOCK_CONTROL;
	}
}
