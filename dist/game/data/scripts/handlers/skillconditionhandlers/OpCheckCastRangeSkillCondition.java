package handlers.skillconditionhandlers;

import org.emrgcore.gameserver.geoengine.GeoEngine;
import org.emrgcore.gameserver.model.StatSet;
import org.emrgcore.gameserver.model.WorldObject;
import org.emrgcore.gameserver.model.actor.Creature;
import org.emrgcore.gameserver.model.skill.ISkillCondition;
import org.emrgcore.gameserver.model.skill.Skill;

public class OpCheckCastRangeSkillCondition implements ISkillCondition
{
	private final int _distance;
	
	public OpCheckCastRangeSkillCondition(StatSet params)
	{
		_distance = params.getInt("distance");
	}
	
	@Override
	public boolean canUse(Creature caster, Skill skill, WorldObject target)
	{
		return (target != null) //
			&& (caster.calculateDistance3D(target) >= _distance) //
			&& GeoEngine.getInstance().canSeeTarget(caster, target);
	}
}
