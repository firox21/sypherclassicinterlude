package handlers.effecthandlers;

import org.emrgcore.gameserver.ai.CtrlIntention;
import org.emrgcore.gameserver.model.StatSet;
import org.emrgcore.gameserver.model.actor.Attackable;
import org.emrgcore.gameserver.model.actor.Creature;
import org.emrgcore.gameserver.model.effects.AbstractEffect;
import org.emrgcore.gameserver.model.effects.EffectFlag;
import org.emrgcore.gameserver.model.item.instance.Item;
import org.emrgcore.gameserver.model.skill.Skill;

/**
 * Passive effect implementation.
 */
public class Passive extends AbstractEffect
{
	public Passive(StatSet params)
	{
	}
	
	@Override
	public long getEffectFlags()
	{
		return EffectFlag.PASSIVE.getMask();
	}
	
	@Override
	public boolean canStart(Creature effector, Creature effected, Skill skill)
	{
		return effected.isAttackable();
	}
	
	@Override
	public void onStart(Creature effector, Creature effected, Skill skill, Item item)
	{
		
		if (!effected.isAttackable())
		{
			return;
		}
		
		if (effected.isPlayer() || effected.isRaid())
		{
			return;
		}
		
		final Attackable target = effected.asAttackable();
		target.setTarget(null);
		target.setWalking();
		target.getAI().setIntention(CtrlIntention.AI_INTENTION_ACTIVE);
		
	}
}
