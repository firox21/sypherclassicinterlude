package handlers.skillconditionhandlers;

import org.emrgcore.gameserver.model.StatSet;
import org.emrgcore.gameserver.model.WorldObject;
import org.emrgcore.gameserver.model.actor.Creature;
import org.emrgcore.gameserver.model.actor.stat.PlayerStat;
import org.emrgcore.gameserver.model.skill.ISkillCondition;
import org.emrgcore.gameserver.model.skill.Skill;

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
