package handlers.skillconditionhandlers;

import org.emrgcore.gameserver.model.StatSet;
import org.emrgcore.gameserver.model.WorldObject;
import org.emrgcore.gameserver.model.actor.Creature;
import org.emrgcore.gameserver.model.instancezone.Instance;
import org.emrgcore.gameserver.model.skill.ISkillCondition;
import org.emrgcore.gameserver.model.skill.Skill;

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
