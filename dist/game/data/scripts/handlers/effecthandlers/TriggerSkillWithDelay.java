package handlers.effecthandlers;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.syphercore.commons.threads.ThreadPool;
import org.syphercore.gameserver.model.StatSet;
import org.syphercore.gameserver.model.actor.Creature;
import org.syphercore.gameserver.model.effects.AbstractEffect;
import org.syphercore.gameserver.model.holders.SkillHolder;
import org.syphercore.gameserver.model.item.instance.Item;
import org.syphercore.gameserver.model.skill.Skill;
import org.syphercore.gameserver.model.skill.SkillCaster;

public class TriggerSkillWithDelay extends AbstractEffect
{
	private final List<SkillHolder> _triggerSkill;
	private final List<Integer> _delay;
	
	public TriggerSkillWithDelay(StatSet params)
	{
		final String triggerSkills = params.getString("triggerSkill", "");
		if (triggerSkills.isEmpty())
		{
			_triggerSkill = Collections.emptyList();
		}
		else
		{
			final String[] split = triggerSkills.split(";");
			_triggerSkill = new ArrayList<>(split.length);
			
			for (String skill : split)
			{
				final String[] splitSkill = skill.split(",");
				if (splitSkill.length == 1)
				{
					_triggerSkill.add(new SkillHolder(Integer.parseInt(splitSkill[0]), 1));
				}
				else
				{
					_triggerSkill.add(new SkillHolder(Integer.parseInt(splitSkill[0]), Integer.parseInt(splitSkill[1])));
				}
			}
		}
		
		final String delays = params.getString("delay", "");
		if (triggerSkills.isEmpty())
		{
			final int size = _triggerSkill.size();
			_delay = new ArrayList<>(size);
			for (int i = 0; i < size; i++)
			{
				_delay.add(1000);
			}
		}
		else
		{
			final String[] split = delays.split(";");
			if (split.length == 1)
			{
				final int size = _triggerSkill.size();
				_delay = new ArrayList<>(size);
				
				final int delay = Integer.parseInt(split[0]);
				for (int i = 0; i < size; i++)
				{
					_delay.add(delay);
				}
			}
			else
			{
				_delay = new ArrayList<>(split.length);
				for (String delay : split)
				{
					_delay.add(Integer.parseInt(delay));
				}
			}
		}
	}
	
	@Override
	public boolean isInstant()
	{
		return true;
	}
	
	@Override
	public void instant(Creature effector, Creature effected, Skill skill, Item item)
	{
		int delay = 0;
		int index = 0;
		for (SkillHolder holder : _triggerSkill)
		{
			delay += _delay.get(index++);
			ThreadPool.schedule(() -> SkillCaster.triggerCast(effector, effected, holder.getSkill()), delay);
		}
	}
}
