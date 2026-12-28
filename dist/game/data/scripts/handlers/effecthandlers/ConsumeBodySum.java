package handlers.effecthandlers;

import org.syphercore.commons.threads.ThreadPool;
import org.syphercore.gameserver.model.StatSet;
import org.syphercore.gameserver.model.actor.Creature;
import org.syphercore.gameserver.model.effects.AbstractEffect;
import org.syphercore.gameserver.model.item.instance.Item;
import org.syphercore.gameserver.model.skill.EffectScope;
import org.syphercore.gameserver.model.skill.Skill;
import org.syphercore.gameserver.model.stats.Formulas;
import org.syphercore.gameserver.taskmanager.DecayTaskManager;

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
