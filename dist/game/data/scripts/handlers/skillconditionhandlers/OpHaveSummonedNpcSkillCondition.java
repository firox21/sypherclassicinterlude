package handlers.skillconditionhandlers;

import org.emrgcore.gameserver.model.StatSet;
import org.emrgcore.gameserver.model.WorldObject;
import org.emrgcore.gameserver.model.actor.Creature;
import org.emrgcore.gameserver.model.actor.Npc;
import org.emrgcore.gameserver.model.skill.ISkillCondition;
import org.emrgcore.gameserver.model.skill.Skill;

public class OpHaveSummonedNpcSkillCondition implements ISkillCondition
{
	private final int _npcId;
	
	public OpHaveSummonedNpcSkillCondition(StatSet params)
	{
		_npcId = params.getInt("npcId");
	}
	
	@Override
	public boolean canUse(Creature caster, Skill skill, WorldObject target)
	{
		for (Npc npc : caster.getSummonedNpcs())
		{
			if (npc.getId() == _npcId)
			{
				return true;
			}
		}
		return false;
	}
}
