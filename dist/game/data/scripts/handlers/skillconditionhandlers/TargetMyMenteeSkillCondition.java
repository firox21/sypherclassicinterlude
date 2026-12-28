package handlers.skillconditionhandlers;

import org.syphercore.gameserver.instancemanager.MentorManager;
import org.syphercore.gameserver.model.StatSet;
import org.syphercore.gameserver.model.WorldObject;
import org.syphercore.gameserver.model.actor.Creature;
import org.syphercore.gameserver.model.skill.ISkillCondition;
import org.syphercore.gameserver.model.skill.Skill;

public class TargetMyMenteeSkillCondition implements ISkillCondition
{
	public TargetMyMenteeSkillCondition(StatSet params)
	{
	}
	
	@Override
	public boolean canUse(Creature caster, Skill skill, WorldObject target)
	{
		if ((target == null) || !target.isPlayer())
		{
			return false;
		}
		return MentorManager.getInstance().getMentee(caster.getObjectId(), target.getObjectId()) != null;
	}
}
