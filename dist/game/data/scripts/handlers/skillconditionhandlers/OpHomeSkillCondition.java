package handlers.skillconditionhandlers;

import org.emrgcore.gameserver.data.xml.ClanHallData;
import org.emrgcore.gameserver.enums.ResidenceType;
import org.emrgcore.gameserver.instancemanager.CastleManager;
import org.emrgcore.gameserver.instancemanager.FortManager;
import org.emrgcore.gameserver.model.StatSet;
import org.emrgcore.gameserver.model.WorldObject;
import org.emrgcore.gameserver.model.actor.Creature;
import org.emrgcore.gameserver.model.clan.Clan;
import org.emrgcore.gameserver.model.skill.ISkillCondition;
import org.emrgcore.gameserver.model.skill.Skill;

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
