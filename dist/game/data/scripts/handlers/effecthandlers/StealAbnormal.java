package handlers.effecthandlers;

import java.util.List;

import org.syphercore.gameserver.enums.DispelSlotType;
import org.syphercore.gameserver.enums.SkillFinishType;
import org.syphercore.gameserver.model.StatSet;
import org.syphercore.gameserver.model.actor.Creature;
import org.syphercore.gameserver.model.effects.AbstractEffect;
import org.syphercore.gameserver.model.effects.EffectType;
import org.syphercore.gameserver.model.item.instance.Item;
import org.syphercore.gameserver.model.skill.BuffInfo;
import org.syphercore.gameserver.model.skill.EffectScope;
import org.syphercore.gameserver.model.skill.Skill;
import org.syphercore.gameserver.model.stats.Formulas;

/**
 * Steal Abnormal effect implementation.
 */
public class StealAbnormal extends AbstractEffect
{
	private final DispelSlotType _slot;
	private final int _rate;
	private final int _max;
	
	public StealAbnormal(StatSet params)
	{
		_slot = params.getEnum("slot", DispelSlotType.class, DispelSlotType.BUFF);
		_rate = params.getInt("rate", 0);
		_max = params.getInt("max", 0);
	}
	
	@Override
	public EffectType getEffectType()
	{
		return EffectType.STEAL_ABNORMAL;
	}
	
	@Override
	public boolean isInstant()
	{
		return true;
	}
	
	@Override
	public void instant(Creature effector, Creature effected, Skill skill, Item item)
	{
		if (effected.isPlayer() && (effector != effected))
		{
			final List<BuffInfo> toSteal = Formulas.calcCancelStealEffects(effector, effected, skill, _slot, _rate, _max);
			if (toSteal.isEmpty())
			{
				return;
			}
			
			for (BuffInfo infoToSteal : toSteal)
			{
				// Invert effected and effector.
				final BuffInfo stolen = new BuffInfo(effected, effector, infoToSteal.getSkill(), false, null, null);
				stolen.setAbnormalTime(infoToSteal.getTime()); // Copy the remaining time.
				// To include all the effects, it's required to go through the template rather the buff info.
				infoToSteal.getSkill().applyEffectScope(EffectScope.GENERAL, stolen, true, true);
				effected.getEffectList().remove(infoToSteal, SkillFinishType.REMOVED, true, true);
				effector.getEffectList().add(stolen);
			}
		}
	}
}