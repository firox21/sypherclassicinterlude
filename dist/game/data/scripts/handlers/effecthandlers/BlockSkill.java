package handlers.effecthandlers;

import java.util.HashSet;
import java.util.Set;

import org.syphercore.gameserver.model.StatSet;
import org.syphercore.gameserver.model.actor.Creature;
import org.syphercore.gameserver.model.effects.AbstractEffect;
import org.syphercore.gameserver.model.events.EventType;
import org.syphercore.gameserver.model.events.impl.creature.OnCreatureSkillUse;
import org.syphercore.gameserver.model.events.listeners.FunctionEventListener;
import org.syphercore.gameserver.model.events.returns.TerminateReturn;
import org.syphercore.gameserver.model.item.instance.Item;
import org.syphercore.gameserver.model.skill.Skill;

/**
 * Block Skills by isMagic type or skill id.
 */
public class BlockSkill extends AbstractEffect
{
	private final Set<Integer> _magicTypes = new HashSet<>();
	private final Set<Integer> _skillIds = new HashSet<>();
	
	public BlockSkill(StatSet params)
	{
		if (params.contains("magicTypes"))
		{
			for (int id : params.getIntArray("magicTypes", ";"))
			{
				_magicTypes.add(id);
			}
		}
		if (params.contains("skillIds"))
		{
			for (int id : params.getIntArray("skillIds", ";"))
			{
				_skillIds.add(id);
			}
		}
	}
	
	@Override
	public void onStart(Creature effector, Creature effected, Skill skill, Item item)
	{
		if (_magicTypes.isEmpty() && _skillIds.isEmpty())
		{
			return;
		}
		
		effected.addListener(new FunctionEventListener(effected, EventType.ON_CREATURE_SKILL_USE, (OnCreatureSkillUse event) -> onSkillUseEvent(event), this));
	}
	
	@Override
	public void onExit(Creature effector, Creature effected, Skill skill)
	{
		effected.removeListenerIf(EventType.ON_CREATURE_SKILL_USE, listener -> listener.getOwner() == this);
	}
	
	private TerminateReturn onSkillUseEvent(OnCreatureSkillUse event)
	{
		if (_magicTypes.contains(event.getSkill().getMagicType()) || _skillIds.contains(event.getSkill().getId()))
		{
			return new TerminateReturn(true, true, true);
		}
		
		return null;
	}
}
