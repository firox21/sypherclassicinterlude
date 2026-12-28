package handlers.skillconditionhandlers;

import org.syphercore.gameserver.instancemanager.ZoneManager;
import org.syphercore.gameserver.model.StatSet;
import org.syphercore.gameserver.model.WorldObject;
import org.syphercore.gameserver.model.actor.Creature;
import org.syphercore.gameserver.model.skill.ISkillCondition;
import org.syphercore.gameserver.model.skill.Skill;
import org.syphercore.gameserver.model.zone.ZoneType;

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