package handlers.effecthandlers;

import org.syphercore.gameserver.data.xml.SkillData;
import org.syphercore.gameserver.model.StatSet;
import org.syphercore.gameserver.model.actor.Creature;
import org.syphercore.gameserver.model.effects.AbstractEffect;
import org.syphercore.gameserver.model.item.instance.Item;
import org.syphercore.gameserver.model.skill.Skill;

/**
 * Set Skill effect implementation.
 */
public class SetSkill extends AbstractEffect
{
	private final int _skillId;
	private final int _skillLevel;
	
	public SetSkill(StatSet params)
	{
		_skillId = params.getInt("skillId", 0);
		_skillLevel = params.getInt("skillLevel", 1);
	}
	
	@Override
	public boolean isInstant()
	{
		return true;
	}
	
	@Override
	public void instant(Creature effector, Creature effected, Skill skill, Item item)
	{
		if (!effected.isPlayer())
		{
			return;
		}
		
		final Skill setSkill = SkillData.getInstance().getSkill(_skillId, _skillLevel);
		if (setSkill == null)
		{
			return;
		}
		
		effected.asPlayer().addSkill(setSkill, true);
	}
}
