package handlers.skillconditionhandlers;

import org.syphercore.gameserver.model.StatSet;
import org.syphercore.gameserver.model.WorldObject;
import org.syphercore.gameserver.model.actor.Creature;
import org.syphercore.gameserver.model.skill.ISkillCondition;
import org.syphercore.gameserver.model.skill.Skill;
import org.syphercore.gameserver.model.stats.BaseStat;

public class OpBaseStatSkillCondition implements ISkillCondition
{
	private final BaseStat _stat;
	private final int _min;
	private final int _max;
	
	public OpBaseStatSkillCondition(StatSet params)
	{
		_stat = params.getEnum("stat", BaseStat.class);
		_min = params.getInt("min", 0);
		_max = params.getInt("max", 2147483647);
	}
	
	@Override
	public boolean canUse(Creature caster, Skill skill, WorldObject target)
	{
		int currentValue = 0;
		switch (_stat)
		{
			case STR:
			{
				currentValue = caster.getSTR();
				break;
			}
			case INT:
			{
				currentValue = caster.getINT();
				break;
			}
			case DEX:
			{
				currentValue = caster.getDEX();
				break;
			}
			case WIT:
			{
				currentValue = caster.getWIT();
				break;
			}
			case CON:
			{
				currentValue = caster.getCON();
				break;
			}
			case MEN:
			{
				currentValue = caster.getMEN();
				break;
			}
		}
		
		return (currentValue >= _min) && (currentValue <= _max);
	}
}
