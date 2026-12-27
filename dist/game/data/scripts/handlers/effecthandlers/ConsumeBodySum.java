package handlers.effecthandlers;

import org.emrgcore.commons.threads.ThreadPool;
import org.emrgcore.gameserver.model.StatSet;
import org.emrgcore.gameserver.model.actor.Creature;
import org.emrgcore.gameserver.model.effects.AbstractEffect;
import org.emrgcore.gameserver.model.item.instance.Item;
import org.emrgcore.gameserver.model.skill.EffectScope;
import org.emrgcore.gameserver.model.skill.Skill;
import org.emrgcore.gameserver.model.stats.Formulas;
import org.emrgcore.gameserver.taskmanager.DecayTaskManager;

/**
 * Consume Body effect implementation.
 */
public class ConsumeBodySum extends AbstractEffect
{
	public ConsumeBodySum(StatSet params)
	{
	}
	
	@Override
	public boolean isInstant()
	{
		return true;
	}
	
	@Override
	public void instant(Creature effector, Creature effected, Skill skill, Item item)
	{
		if ((effector == null) || (effected == null) || !effected.isNpc() || !effected.isDead())
		{
			return;
		}
		
		if (skill.hasEffects(EffectScope.START))
		{
			DecayTaskManager.getInstance().cancel(effected);
			ThreadPool.schedule(() -> effected.onDecay(), Formulas.calcAtkSpd(effector, skill, skill.getHitTime() + skill.getCoolTime()));
		}
		else
		{
			effected.asNpc().endDecayTask();
		}
	}
}
