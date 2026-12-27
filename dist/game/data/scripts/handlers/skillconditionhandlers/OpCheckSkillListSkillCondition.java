package handlers.skillconditionhandlers;

import java.util.List;

import org.emrgcore.gameserver.enums.SkillConditionAffectType;
import org.emrgcore.gameserver.model.StatSet;
import org.emrgcore.gameserver.model.WorldObject;
import org.emrgcore.gameserver.model.actor.Creature;
import org.emrgcore.gameserver.model.actor.Player;
import org.emrgcore.gameserver.model.skill.ISkillCondition;
import org.emrgcore.gameserver.model.skill.Skill;

public class OpCheckSkillListSkillCondition implements ISkillCondition
{
	private final List<Integer> _skillIds;
	private final SkillConditionAffectType _affectType;
	
	public OpCheckSkillListSkillCondition(StatSet params)
	{
		_skillIds = params.getList("skillIds", Integer.class);
		_affectType = params.getEnum("affectType", SkillConditionAffectType.class);
	}
	
	@Override
	public boolean canUse(Creature caster, Skill skill, WorldObject target)
	{
		switch (_affectType)
		{
			case CASTER:
			{
				for (int id : _skillIds)
				{
					if (caster.getSkillLevel(id) > 0)
					{
						return true;
					}
				}
				break;
			}
			case TARGET:
			{
				if ((target != null) && !target.isPlayer())
				{
					final Player player = target.asPlayer();
					for (int id : _skillIds)
					{
						if (player.getSkillLevel(id) > 0)
						{
							return true;
						}
					}
				}
				break;
			}
		}
		return false;
	}
}
