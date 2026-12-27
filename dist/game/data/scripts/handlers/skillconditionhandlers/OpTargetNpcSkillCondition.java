package handlers.skillconditionhandlers;

import java.util.HashSet;
import java.util.Set;

import org.emrgcore.gameserver.model.StatSet;
import org.emrgcore.gameserver.model.WorldObject;
import org.emrgcore.gameserver.model.actor.Creature;
import org.emrgcore.gameserver.model.skill.ISkillCondition;
import org.emrgcore.gameserver.model.skill.Skill;

public class OpTargetNpcSkillCondition implements ISkillCondition
{
	private final Set<Integer> _npcIds = new HashSet<>();
	
	public OpTargetNpcSkillCondition(StatSet params)
	{
		_npcIds.addAll(params.getList("npcIds", Integer.class));
	}
	
	@Override
	public boolean canUse(Creature caster, Skill skill, WorldObject target)
	{
		final WorldObject actualTarget = (caster == null) || !caster.isPlayer() ? target : caster.getTarget();
		return (actualTarget != null) && (actualTarget.isNpc() || actualTarget.isDoor()) && _npcIds.contains(actualTarget.getId());
	}
}
