package handlers.skillconditionhandlers;

import java.util.HashSet;
import java.util.Set;

import org.syphercore.gameserver.model.StatSet;
import org.syphercore.gameserver.model.WorldObject;
import org.syphercore.gameserver.model.actor.Creature;
import org.syphercore.gameserver.model.skill.ISkillCondition;
import org.syphercore.gameserver.model.skill.Skill;

public class OpTargetDoorSkillCondition implements ISkillCondition
{
	private final Set<Integer> _doorIds = new HashSet<>();
	
	public OpTargetDoorSkillCondition(StatSet params)
	{
		_doorIds.addAll(params.getList("doorIds", Integer.class));
	}
	
	@Override
	public boolean canUse(Creature caster, Skill skill, WorldObject target)
	{
		return (target != null) && target.isDoor() && _doorIds.contains(target.getId());
	}
}
