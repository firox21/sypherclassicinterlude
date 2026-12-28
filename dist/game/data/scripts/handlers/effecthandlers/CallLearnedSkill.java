package handlers.effecthandlers;

import org.syphercore.gameserver.model.StatSet;
import org.syphercore.gameserver.model.actor.Creature;
import org.syphercore.gameserver.model.effects.AbstractEffect;
import org.syphercore.gameserver.model.item.instance.Item;
import org.syphercore.gameserver.model.skill.Skill;
import org.syphercore.gameserver.model.skill.SkillCaster;

/**
 * Call Learned Skill by Level effect implementation.
 */
public class CallLearnedSkill extends AbstractEffect
{
	private final int _skillId;
	
	public CallLearnedSkill(StatSet params)
	{
		_skillId = params.getInt("skillId");
	}
	
	@Override
	public boolean isInstant()
	{
		return true;
	}
	
	@Override
	public void instant(Creature effector, Creature effected, Skill skill, Item item)
	{
		final Skill knownSkill = effector.getKnownSkill(_skillId);
		if (knownSkill != null)
		{
			SkillCaster.triggerCast(effector, effected, knownSkill);
		}
	}
}