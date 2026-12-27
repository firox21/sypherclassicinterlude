package handlers.skillconditionhandlers;

import org.emrgcore.gameserver.model.StatSet;
import org.emrgcore.gameserver.model.WorldObject;
import org.emrgcore.gameserver.model.actor.Creature;
import org.emrgcore.gameserver.model.skill.ISkillCondition;
import org.emrgcore.gameserver.model.skill.Skill;

public class CheckSexSkillCondition implements ISkillCondition
{
	private final boolean _isFemale;
	
	public CheckSexSkillCondition(StatSet params)
	{
		_isFemale = params.getBoolean("isFemale");
	}
	
	@Override
	public boolean canUse(Creature caster, Skill skill, WorldObject target)
	{
		return caster.isPlayer() && (caster.asPlayer().getAppearance().isFemale() == _isFemale);
	}
}
