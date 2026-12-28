package handlers.skillconditionhandlers;

import org.syphercore.gameserver.model.StatSet;
import org.syphercore.gameserver.model.WorldObject;
import org.syphercore.gameserver.model.actor.Creature;
import org.syphercore.gameserver.model.skill.ISkillCondition;
import org.syphercore.gameserver.model.skill.Skill;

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
