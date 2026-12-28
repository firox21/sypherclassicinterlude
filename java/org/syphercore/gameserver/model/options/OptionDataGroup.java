package org.syphercore.gameserver.model.options;

import java.util.List;

import org.syphercore.commons.util.Rnd;

public class OptionDataGroup
{
	private final List<OptionDataCategory> _categories;
	
	public OptionDataGroup(List<OptionDataCategory> categories)
	{
		_categories = categories;
	}
	
	Options getRandomEffect()
	{
		Options result = null;
		do
		{
			double random = Rnd.nextDouble() * 100.0;
			for (OptionDataCategory category : _categories)
			{
				if (category.getChance() >= random)
				{
					result = category.getRandomOptions();
					break;
				}
				
				random -= category.getChance();
			}
		}
		while (result == null);
		// Should never get there
		return result;
	}
}