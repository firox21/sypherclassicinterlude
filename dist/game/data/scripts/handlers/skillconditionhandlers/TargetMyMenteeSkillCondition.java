package handlers.skillconditionhandlers;

import org.emrgcore.gameserver.instancemanager.MentorManager;
import org.emrgcore.gameserver.model.StatSet;
import org.emrgcore.gameserver.model.WorldObject;
import org.emrgcore.gameserver.model.actor.Creature;
import org.emrgcore.gameserver.model.skill.ISkillCondition;
import org.emrgcore.gameserver.model.skill.Skill;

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
