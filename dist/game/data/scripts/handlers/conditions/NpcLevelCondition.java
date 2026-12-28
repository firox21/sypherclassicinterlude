package handlers.conditions;

import org.syphercore.gameserver.model.StatSet;
import org.syphercore.gameserver.model.WorldObject;
import org.syphercore.gameserver.model.actor.Creature;
import org.syphercore.gameserver.model.conditions.ICondition;

public class NpcLevelCondition implements ICondition
{
	private final int _minLevel;
	private final int _maxLevel;
	
	public NpcLevelCondition(StatSet params)
	{
		_minLevel = params.getInt("minLevel");
		_maxLevel = params.getInt("maxLevel");
	}
	
	@Override
	public boolean test(Creature creature, WorldObject object)
	{
		return object.isNpc() && (object.asCreature().getLevel() >= _minLevel) && (object.asCreature().getLevel() < _maxLevel);
	}
}
