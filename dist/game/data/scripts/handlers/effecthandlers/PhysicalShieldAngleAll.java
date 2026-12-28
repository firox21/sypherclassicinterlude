package handlers.effecthandlers;

import org.syphercore.gameserver.model.StatSet;
import org.syphercore.gameserver.model.effects.AbstractEffect;
import org.syphercore.gameserver.model.effects.EffectFlag;

public class PhysicalShieldAngleAll extends AbstractEffect
{
	public PhysicalShieldAngleAll(StatSet params)
	{
	}
	
	@Override
	public long getEffectFlags()
	{
		return EffectFlag.PHYSICAL_SHIELD_ANGLE_ALL.getMask();
	}
}
