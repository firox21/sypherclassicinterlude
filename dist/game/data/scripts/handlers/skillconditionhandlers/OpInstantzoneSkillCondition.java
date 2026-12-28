package handlers.skillconditionhandlers;

import org.syphercore.gameserver.model.StatSet;
import org.syphercore.gameserver.model.WorldObject;
import org.syphercore.gameserver.model.actor.Creature;
import org.syphercore.gameserver.model.instancezone.Instance;
import org.syphercore.gameserver.model.skill.ISkillCondition;
import org.syphercore.gameserver.model.skill.Skill;

public class OpInstantzoneSkillCondition implements ISkillCondition
{
	private final int _instanceId;
	
	public OpInstantzoneSkillCondition(StatSet params)
	{
		_instanceId = params.getInt("instanceId");
	}
	
	@Override
	public boolean canUse(Creature caster, Skill skill, WorldObject target)
	{
		final Instance instance = caster.getInstanceWorld();
		return (instance != null) && (instance.getTemplateId() == _instanceId);
	}
}
