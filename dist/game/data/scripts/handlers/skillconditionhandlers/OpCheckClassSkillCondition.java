package handlers.skillconditionhandlers;

import org.emrgcore.gameserver.enums.ClassId;
import org.emrgcore.gameserver.enums.SkillConditionAffectType;
import org.emrgcore.gameserver.model.StatSet;
import org.emrgcore.gameserver.model.WorldObject;
import org.emrgcore.gameserver.model.actor.Creature;
import org.emrgcore.gameserver.model.skill.ISkillCondition;
import org.emrgcore.gameserver.model.skill.Skill;

public class OpCheckClassSkillCondition implements ISkillCondition
{
	private final ClassId _classId;
	private final SkillConditionAffectType _affectType;
	private final boolean _isWithin;
	
	public OpCheckClassSkillCondition(StatSet params)
	{
		_classId = params.getEnum("classId", ClassId.class);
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
				return caster.isPlayer() && (_isWithin == (_classId == caster.asPlayer().getClassId()));
			}
			case TARGET:
			{
				if ((target != null) && !target.isPlayer())
				{
					return _isWithin == (_classId == target.asPlayer().getClassId());
				}
				break;
			}
		}
		return false;
	}
}
