package handlers.skillconditionhandlers;

import org.emrgcore.gameserver.model.StatSet;
import org.emrgcore.gameserver.model.WorldObject;
import org.emrgcore.gameserver.model.actor.Creature;
import org.emrgcore.gameserver.model.clan.Clan;
import org.emrgcore.gameserver.model.skill.ISkillCondition;
import org.emrgcore.gameserver.model.skill.Skill;

public class OpPledgeSkillCondition implements ISkillCondition
{
	private final int _level;
	
	public OpPledgeSkillCondition(StatSet params)
	{
		_level = params.getInt("level");
	}
	
	@Override
	public boolean canUse(Creature caster, Skill skill, WorldObject target)
	{
		final Clan clan = caster.getClan();
		return (clan != null) && (clan.getLevel() >= _level);
	}
}
