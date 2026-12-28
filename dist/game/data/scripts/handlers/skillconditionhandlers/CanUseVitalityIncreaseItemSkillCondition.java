package handlers.skillconditionhandlers;

import org.syphercore.gameserver.model.StatSet;
import org.syphercore.gameserver.model.WorldObject;
import org.syphercore.gameserver.model.actor.Creature;
import org.syphercore.gameserver.model.actor.stat.PlayerStat;
import org.syphercore.gameserver.model.skill.ISkillCondition;
import org.syphercore.gameserver.model.skill.Skill;

public class CanUseVitalityIncreaseItemSkillCondition implements ISkillCondition
{
	private final int _amount;
	
	public CanUseVitalityIncreaseItemSkillCondition(StatSet params)
	{
		_amount = params.getInt("amount", 0);
	}
	
	@Override
	public boolean canUse(Creature caster, Skill skill, WorldObject target)
	{
		return caster.isPlayer() && ((caster.asPlayer().getVitalityPoints() + _amount) <= PlayerStat.MAX_VITALITY_POINTS);
	}
}
