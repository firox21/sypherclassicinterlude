package handlers.skillconditionhandlers;

import java.util.List;

import org.syphercore.gameserver.model.StatSet;
import org.syphercore.gameserver.model.World;
import org.syphercore.gameserver.model.WorldObject;
import org.syphercore.gameserver.model.actor.Creature;
import org.syphercore.gameserver.model.actor.Npc;
import org.syphercore.gameserver.model.skill.ISkillCondition;
import org.syphercore.gameserver.model.skill.Skill;

public class OpExistNpcSkillCondition implements ISkillCondition
{
	private final List<Integer> _npcIds;
	private final int _range;
	private final boolean _isAround;
	
	public OpExistNpcSkillCondition(StatSet params)
	{
		_npcIds = params.getList("npcIds", Integer.class);
		_range = params.getInt("range");
		_isAround = params.getBoolean("isAround");
	}
	
	@Override
	public boolean canUse(Creature caster, Skill skill, WorldObject target)
	{
		for (Npc npc : World.getInstance().getVisibleObjectsInRange(caster, Npc.class, _range))
		{
			if (_npcIds.contains(npc.getId()))
			{
				return _isAround;
			}
		}
		return !_isAround;
	}
}
