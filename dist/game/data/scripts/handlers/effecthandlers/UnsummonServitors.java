package handlers.effecthandlers;

import org.syphercore.gameserver.model.StatSet;
import org.syphercore.gameserver.model.actor.Creature;
import org.syphercore.gameserver.model.effects.AbstractEffect;
import org.syphercore.gameserver.model.item.instance.Item;
import org.syphercore.gameserver.model.skill.Skill;

/**
 * Unsummon my servitors effect implementation.
 */
public class UnsummonServitors extends AbstractEffect
{
	public UnsummonServitors(StatSet params)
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
		if (effector.hasServitors())
		{
			effector.getServitors().values().forEach(servitor ->
			{
				servitor.abortAttack();
				servitor.abortCast();
				servitor.stopAllEffects();
				
				servitor.unSummon(effector.asPlayer());
			});
		}
	}
}
