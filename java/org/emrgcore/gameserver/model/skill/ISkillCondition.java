package org.emrgcore.gameserver.model.skill;

import org.emrgcore.gameserver.model.WorldObject;
import org.emrgcore.gameserver.model.actor.Creature;

public interface ISkillCondition
{
	boolean canUse(Creature caster, Skill skill, WorldObject target);
}
