package handlers.skillconditionhandlers;

import org.emrgcore.gameserver.model.StatSet;
import org.emrgcore.gameserver.model.WorldObject;
import org.emrgcore.gameserver.model.actor.Creature;
import org.emrgcore.gameserver.model.skill.ISkillCondition;
import org.emrgcore.gameserver.model.skill.Skill;
import org.emrgcore.gameserver.model.zone.ZoneId;

public class CanUseInBattlefieldSkillCondition implements ISkillCondition
{
	public CanUseInBattlefieldSkillCondition(StatSet params)
	{
	}
	
	@Override
	public boolean canUse(Creature caster, Skill skill, WorldObject target)
	{
		return (caster != null) && caster.isInsideZone(ZoneId.SIEGE);
	}
}
