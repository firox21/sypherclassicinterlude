package handlers.skillconditionhandlers;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.syphercore.gameserver.enums.ClassId;
import org.syphercore.gameserver.enums.SkillConditionAffectType;
import org.syphercore.gameserver.model.StatSet;
import org.syphercore.gameserver.model.WorldObject;
import org.syphercore.gameserver.model.actor.Creature;
import org.syphercore.gameserver.model.skill.ISkillCondition;
import org.syphercore.gameserver.model.skill.Skill;

public class OpCheckClassListSkillCondition implements ISkillCondition
{
	private final Set<ClassId> _classIds = new HashSet<>();
	private final SkillConditionAffectType _affectType;
	private final boolean _isWithin;
	
	public OpCheckClassListSkillCondition(StatSet params)
	{
		final List<ClassId> classIds = params.getEnumList("classIds", ClassId.class);
		if (classIds != null)
		{
			_classIds.addAll(classIds);
		}
		_affectType = params.getEnum("affectType", SkillConditionAffectType.class);
		_isWithin = params.getBoolean("isWithin");
	}
	
	@Override
	public boolean canUse(Creature caster, Skill skill, WorldObject target)
	{
		switch (_affectType)
		{
			case CASTER:
			{
				return caster.isPlayer() && (_classIds.contains(caster.asPlayer().getClassId()) == _isWithin);
			}
			case TARGET:
			{
				return (target != null) && target.isPlayer() && (_classIds.contains(target.asPlayer().getClassId()) == _isWithin);
			}
			default:
			{
				return false;
			}
		}
	}
}
