package org.syphercore.gameserver.model.skill;

import org.syphercore.gameserver.model.WorldObject;
import org.syphercore.gameserver.model.actor.Creature;

public interface ISkillCondition
{
	boolean canUse(Creature caster, Skill skill, WorldObject target);
}
