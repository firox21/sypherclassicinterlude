package handlers.effecthandlers;

import org.syphercore.gameserver.model.StatSet;
import org.syphercore.gameserver.model.effects.AbstractEffect;
import org.syphercore.gameserver.model.effects.EffectFlag;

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
