package handlers.effecthandlers;

import org.emrgcore.gameserver.model.StatSet;
import org.emrgcore.gameserver.model.effects.AbstractEffect;
import org.emrgcore.gameserver.model.effects.EffectFlag;

public class HpCpHealCritical extends AbstractEffect
{
	public HpCpHealCritical(StatSet params)
	{
	}
	
	@Override
	public long getEffectFlags()
	{
		return EffectFlag.HPCPHEAL_CRITICAL.getMask();
	}
}
