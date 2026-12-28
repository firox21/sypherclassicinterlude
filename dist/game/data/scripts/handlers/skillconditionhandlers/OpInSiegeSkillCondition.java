package handlers.skillconditionhandlers;

import java.util.HashSet;
import java.util.Set;

import org.syphercore.gameserver.instancemanager.FortSiegeManager;
import org.syphercore.gameserver.instancemanager.SiegeManager;
import org.syphercore.gameserver.model.StatSet;
import org.syphercore.gameserver.model.WorldObject;
import org.syphercore.gameserver.model.actor.Creature;
import org.syphercore.gameserver.model.siege.FortSiege;
import org.syphercore.gameserver.model.siege.Siege;
import org.syphercore.gameserver.model.skill.ISkillCondition;
import org.syphercore.gameserver.model.skill.Skill;

public class OpInSiegeSkillCondition implements ISkillCondition
{
	private final Set<Integer> _residenceIds = new HashSet<>();
	
	public OpInSiegeSkillCondition(StatSet params)
	{
		_residenceIds.addAll(params.getList("residenceIds", Integer.class));
	}
	
	@Override
	public boolean canUse(Creature caster, Skill skill, WorldObject target)
	{
		for (int id : _residenceIds)
		{
			if (valid(caster, id))
			{
				return true;
			}
		}
		return false;
	}
	
	private boolean valid(Creature caster, int id)
	{
		final FortSiege fortSiege = FortSiegeManager.getInstance().getSiege(id);
		if (fortSiege != null)
		{
			return fortSiege.isInProgress() && fortSiege.getFort().getZone().isInsideZone(caster);
		}
		
		final Siege castleSiege = SiegeManager.getInstance().getSiege(id);
		if (castleSiege != null)
		{
			return castleSiege.isInProgress() && castleSiege.getCastle().getZone().isInsideZone(caster);
		}
		
		// TODO: Check for clan hall siege
		
		return false;
	}
}