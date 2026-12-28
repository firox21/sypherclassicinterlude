package handlers.effecthandlers;

import org.syphercore.gameserver.model.StatSet;
import org.syphercore.gameserver.model.actor.Creature;
import org.syphercore.gameserver.model.effects.AbstractEffect;
import org.syphercore.gameserver.model.item.instance.Item;
import org.syphercore.gameserver.model.skill.Skill;

/**
 * Consume Body effect implementation.
 */
public class ConsumeBody extends AbstractEffect
{
	public ConsumeBody(StatSet params)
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
		if (!effected.isDead() //
			|| (effector.getTarget() != effected) //
			|| (!effected.isNpc() && !effected.isSummon()) //
			|| (effected.isSummon() && (effector != effected.asPlayer())))
		{
			return;
		}
		
		if (effected.isNpc())
		{
			effected.asNpc().endDecayTask();
		}
	}
}
