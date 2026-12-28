package handlers.skillconditionhandlers;

import org.syphercore.gameserver.model.StatSet;
import org.syphercore.gameserver.model.WorldObject;
import org.syphercore.gameserver.model.actor.Creature;
import org.syphercore.gameserver.model.clan.Clan;
import org.syphercore.gameserver.model.skill.ISkillCondition;
import org.syphercore.gameserver.model.skill.Skill;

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
