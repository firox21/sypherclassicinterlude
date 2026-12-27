package handlers.effecthandlers;

import org.emrgcore.gameserver.model.StatSet;
import org.emrgcore.gameserver.model.actor.Creature;
import org.emrgcore.gameserver.model.effects.AbstractEffect;
import org.emrgcore.gameserver.model.effects.EffectFlag;
import org.emrgcore.gameserver.model.skill.Skill;

/**
 * Protection Blessing effect implementation.
 */
public class ProtectionBlessing extends AbstractEffect
{
	public ProtectionBlessing(StatSet params)
	{
	}
	
	@Override
	public boolean canStart(Creature effector, Creature effected, Skill skill)
	{
		return (effector != null) && (effected != null) && effected.isPlayer();
	}
	
	@Override
	public long getEffectFlags()
	{
		return EffectFlag.PROTECTION_BLESSING.getMask();
	}
}