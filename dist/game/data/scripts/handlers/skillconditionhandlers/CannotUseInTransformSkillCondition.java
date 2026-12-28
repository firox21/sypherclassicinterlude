package handlers.skillconditionhandlers;

import org.syphercore.gameserver.model.StatSet;
import org.syphercore.gameserver.model.WorldObject;
import org.syphercore.gameserver.model.actor.Creature;
import org.syphercore.gameserver.model.skill.ISkillCondition;
import org.syphercore.gameserver.model.skill.Skill;

public class CannotUseInTransformSkillCondition implements ISkillCondition
{
	private final int _transformId;
	
	public CannotUseInTransformSkillCondition(StatSet params)
	{
		_transformId = params.getInt("transformId", -1);
	}
	
	@Override
	public boolean canUse(Creature caster, Skill skill, WorldObject target)
	{
		return (_transformId > 0) ? caster.getTransformationId() != _transformId : !caster.isTransformed();
	}
}
