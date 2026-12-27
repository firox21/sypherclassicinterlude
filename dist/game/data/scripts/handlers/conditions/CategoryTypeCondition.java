package handlers.conditions;

import java.util.EnumSet;
import java.util.Set;

import org.emrgcore.gameserver.enums.CategoryType;
import org.emrgcore.gameserver.model.StatSet;
import org.emrgcore.gameserver.model.WorldObject;
import org.emrgcore.gameserver.model.actor.Creature;
import org.emrgcore.gameserver.model.conditions.ICondition;

public class CategoryTypeCondition implements ICondition
{
	private final Set<CategoryType> _categoryTypes = EnumSet.noneOf(CategoryType.class);
	
	public CategoryTypeCondition(StatSet params)
	{
		_categoryTypes.addAll(params.getEnumList("category", CategoryType.class));
	}
	
	@Override
	public boolean test(Creature creature, WorldObject target)
	{
		for (CategoryType type : _categoryTypes)
		{
			if (creature.isInCategory(type))
			{
				return true;
			}
		}
		return false;
	}
}
