package handlers.skillconditionhandlers;

import org.emrgcore.gameserver.instancemanager.ZoneManager;
import org.emrgcore.gameserver.model.StatSet;
import org.emrgcore.gameserver.model.WorldObject;
import org.emrgcore.gameserver.model.actor.Creature;
import org.emrgcore.gameserver.model.skill.ISkillCondition;
import org.emrgcore.gameserver.model.skill.Skill;
import org.emrgcore.gameserver.model.zone.ZoneType;

public class OpInZoneSkillCondition implements ISkillCondition
{
	private final ZoneType _zone;
	
	public OpInZoneSkillCondition(StatSet params)
	{
		_zone = ZoneManager.getInstance().getZoneById(params.getInt("zoneId"));
	}
	
	@Override
	public boolean canUse(Creature caster, Skill skill, WorldObject target)
	{
		return (_zone != null) && _zone.isCharacterInZone(caster);
	}
}