package handlers.skillconditionhandlers;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.syphercore.gameserver.model.StatSet;
import org.syphercore.gameserver.model.WorldObject;
import org.syphercore.gameserver.model.actor.Creature;
import org.syphercore.gameserver.model.actor.Summon;
import org.syphercore.gameserver.model.skill.ISkillCondition;
import org.syphercore.gameserver.model.skill.Skill;

public class OpNeedSummonOrPetSkillCondition implements ISkillCondition
{
	private final Set<Integer> _npcIds = new HashSet<>();
	
	public OpNeedSummonOrPetSkillCondition(StatSet params)
	{
		final List<Integer> npcIds = params.getList("npcIds", Integer.class);
		if (npcIds != null)
		{
			_npcIds.addAll(npcIds);
		}
	}
	
	@Override
	public boolean canUse(Creature caster, Skill skill, WorldObject target)
	{
		final Summon pet = caster.getPet();
		if ((pet != null) && _npcIds.contains(pet.getId()))
		{
			return true;
		}
		
		for (Summon summon : caster.getServitors().values())
		{
			if (_npcIds.contains(summon.getId()))
			{
				return true;
			}
		}
		
		return false;
	}
}
