package handlers.effecthandlers;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

import org.syphercore.gameserver.model.StatSet;
import org.syphercore.gameserver.model.actor.Creature;
import org.syphercore.gameserver.model.effects.AbstractEffect;
import org.syphercore.gameserver.model.item.instance.Item;
import org.syphercore.gameserver.model.skill.Skill;

public class DisableSkill extends AbstractEffect
{
	private final Set<Integer> _disabledSkills;
	
	public DisableSkill(StatSet params)
	{
		final String disable = params.getString("disable");
		if ((disable != null) && !disable.isEmpty())
		{
			_disabledSkills = new HashSet<>();
			for (String slot : disable.split(";"))
			{
				_disabledSkills.add(Integer.parseInt(slot));
			}
		}
		else
		{
			_disabledSkills = Collections.emptySet();
		}
	}
	
	@Override
	public void onStart(Creature effector, Creature effected, Skill skill, Item item)
	{
		Skill knownSkill;
		for (int disableSkillId : _disabledSkills)
		{
			knownSkill = effected.getKnownSkill(disableSkillId);
			if (knownSkill != null)
			{
				effected.disableSkill(knownSkill, 0);
			}
		}
	}
	
	@Override
	public void onExit(Creature effector, Creature effected, Skill skill)
	{
		Skill knownSkill;
		for (int enableSkillId : _disabledSkills)
		{
			knownSkill = effected.getKnownSkill(enableSkillId);
			if (knownSkill != null)
			{
				if (effected.isPlayer())
				{
					effected.asPlayer().enableSkill(knownSkill, false);
				}
				else
				{
					effected.enableSkill(knownSkill);
				}
			}
		}
	}
}
