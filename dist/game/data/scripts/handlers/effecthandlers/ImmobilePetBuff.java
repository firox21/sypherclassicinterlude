package handlers.effecthandlers;

import org.syphercore.gameserver.model.StatSet;
import org.syphercore.gameserver.model.actor.Creature;
import org.syphercore.gameserver.model.effects.AbstractEffect;
import org.syphercore.gameserver.model.item.instance.Item;
import org.syphercore.gameserver.model.skill.Skill;

/**
 * Immobile Pet Buff effect implementation.
 */
public class ImmobilePetBuff extends AbstractEffect
{
	public ImmobilePetBuff(StatSet params)
	{
	}
	
	@Override
	public void onExit(Creature effector, Creature effected, Skill skill)
	{
		effected.setImmobilized(false);
	}
	
	@Override
	public void onStart(Creature effector, Creature effected, Skill skill, Item item)
	{
		if (effected.isSummon() && ((effector == effected) || (effector.isPlayer() && (effected.asSummon().getOwner() == effector))))
		{
			effected.setImmobilized(true);
		}
	}
}