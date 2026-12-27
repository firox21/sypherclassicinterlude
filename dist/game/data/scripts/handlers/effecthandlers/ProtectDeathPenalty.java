package handlers.effecthandlers;

import org.emrgcore.gameserver.model.StatSet;
import org.emrgcore.gameserver.model.effects.AbstractEffect;
import org.emrgcore.gameserver.model.effects.EffectFlag;

public class ProtectDeathPenalty extends AbstractEffect
{
	public ProtectDeathPenalty(StatSet params)
	{
	}
	
	@Override
	public long getEffectFlags()
	{
		return EffectFlag.PROTECT_DEATH_PENALTY.getMask();
	}
}
