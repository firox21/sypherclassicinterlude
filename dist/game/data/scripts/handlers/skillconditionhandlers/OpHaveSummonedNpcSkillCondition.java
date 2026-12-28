package handlers.skillconditionhandlers;

import org.syphercore.gameserver.model.StatSet;
import org.syphercore.gameserver.model.WorldObject;
import org.syphercore.gameserver.model.actor.Creature;
import org.syphercore.gameserver.model.actor.Npc;
import org.syphercore.gameserver.model.skill.ISkillCondition;
import org.syphercore.gameserver.model.skill.Skill;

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
