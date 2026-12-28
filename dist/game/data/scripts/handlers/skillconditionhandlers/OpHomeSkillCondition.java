package handlers.skillconditionhandlers;

import org.syphercore.gameserver.data.xml.ClanHallData;
import org.syphercore.gameserver.enums.ResidenceType;
import org.syphercore.gameserver.instancemanager.CastleManager;
import org.syphercore.gameserver.instancemanager.FortManager;
import org.syphercore.gameserver.model.StatSet;
import org.syphercore.gameserver.model.WorldObject;
import org.syphercore.gameserver.model.actor.Creature;
import org.syphercore.gameserver.model.clan.Clan;
import org.syphercore.gameserver.model.skill.ISkillCondition;
import org.syphercore.gameserver.model.skill.Skill;

public class OpHomeSkillCondition implements ISkillCondition
{
	private final ResidenceType _type;
	
	public OpHomeSkillCondition(StatSet params)
	{
		_type = params.getEnum("type", ResidenceType.class);
	}
	
	@Override
	public boolean canUse(Creature caster, Skill skill, WorldObject target)
	{
		if (caster.isPlayer())
		{
			final Clan clan = caster.asPlayer().getClan();
			if (clan != null)
			{
				switch (_type)
				{
					case CASTLE:
					{
						return CastleManager.getInstance().getCastleByOwner(clan) != null;
					}
					case FORTRESS:
					{
						return FortManager.getInstance().getFortByOwner(clan) != null;
					}
					case CLANHALL:
					{
						return ClanHallData.getInstance().getClanHallByClan(clan) != null;
					}
				}
			}
		}
		return false;
	}
}
