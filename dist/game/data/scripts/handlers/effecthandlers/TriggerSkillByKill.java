package handlers.effecthandlers;

import org.syphercore.commons.util.Rnd;
import org.syphercore.gameserver.enums.InstanceType;
import org.syphercore.gameserver.model.StatSet;
import org.syphercore.gameserver.model.actor.Creature;
import org.syphercore.gameserver.model.effects.AbstractEffect;
import org.syphercore.gameserver.model.events.EventType;
import org.syphercore.gameserver.model.events.impl.creature.OnCreatureKilled;
import org.syphercore.gameserver.model.events.listeners.ConsumerEventListener;
import org.syphercore.gameserver.model.holders.SkillHolder;
import org.syphercore.gameserver.model.item.instance.Item;
import org.syphercore.gameserver.model.skill.Skill;
import org.syphercore.gameserver.model.skill.SkillCaster;

/**
 * Trigger Skill By Kill effect implementation.
 */
public class TriggerSkillByKill extends AbstractEffect
{
	private final int _chance;
	private final SkillHolder _skill;
	private final InstanceType _victimType;
	
	public TriggerSkillByKill(StatSet params)
	{
		_chance = params.getInt("chance", 100);
		_skill = new SkillHolder(params.getInt("skillId", 0), params.getInt("skillLevel", 0));
		_victimType = params.getEnum("victimType", InstanceType.class, InstanceType.Creature);
	}
	
	@Override
	public void onStart(Creature effector, Creature effected, Skill skill, Item item)
	{
		effected.addListener(new ConsumerEventListener(effected, EventType.ON_CREATURE_KILLED, (OnCreatureKilled event) -> onCreatureKilled(event), this));
	}
	
	@Override
	public void onExit(Creature effector, Creature effected, Skill skill)
	{
		effected.removeListenerIf(EventType.ON_CREATURE_KILLED, listener -> listener.getOwner() == this);
	}
	
	private void onCreatureKilled(OnCreatureKilled event)
	{
		if ((_chance == 0) || ((_skill.getSkillId() == 0) || (_skill.getSkillLevel() == 0)))
		{
			return;
		}
		
		if (Rnd.get(100) > _chance)
		{
			return;
		}
		
		if (!event.getTarget().getInstanceType().isType(_victimType))
		{
			return;
		}
		
		SkillCaster.triggerCast(event.getAttacker(), event.getAttacker(), _skill.getSkill());
	}
}
