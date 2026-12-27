package handlers.skillconditionhandlers;

import org.emrgcore.gameserver.enums.Race;
import org.emrgcore.gameserver.model.StatSet;
import org.emrgcore.gameserver.model.WorldObject;
import org.emrgcore.gameserver.model.actor.Creature;
import org.emrgcore.gameserver.model.skill.ISkillCondition;
import org.emrgcore.gameserver.model.skill.Skill;

public class TargetRaceSkillCondition implements ISkillCondition
{
	private final Race _race;
	
	public TargetRaceSkillCondition(StatSet params)
	{
		_race = params.getEnum("race", Race.class);
	}
	
	@Override
	public boolean canUse(Creature caster, Skill skill, WorldObject target)
	{
		if ((target == null) || !target.isCreature())
		{
			return false;
		}
		final Creature targetCreature = target.asCreature();
		return targetCreature.getRace() == _race;
	}
}
