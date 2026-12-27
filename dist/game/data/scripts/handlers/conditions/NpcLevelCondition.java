package handlers.conditions;

import org.emrgcore.gameserver.model.StatSet;
import org.emrgcore.gameserver.model.WorldObject;
import org.emrgcore.gameserver.model.actor.Creature;
import org.emrgcore.gameserver.model.conditions.ICondition;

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
