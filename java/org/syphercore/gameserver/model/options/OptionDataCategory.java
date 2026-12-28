package org.syphercore.gameserver.model.options;

import java.util.Map;
import java.util.Map.Entry;

import org.syphercore.commons.util.Rnd;

public class OptionDataCategory
{
	private final Map<Options, Double> _options;
	private final double _chance;
	
	public OptionDataCategory(Map<Options, Double> options, double chance)
	{
		_options = options;
		_chance = chance;
	}
	
	Options getRandomOptions()
	{
		Options result = null;
		do
		{
			double random = Rnd.nextDouble() * 100.0;
			for (Entry<Options, Double> entry : _options.entrySet())
			{
				if (entry.getValue() >= random)
				{
					result = entry.getKey();
					break;
				}
				
				random -= entry.getValue();
			}
		}
		while (result == null);
		return result;
	}
	
	public double getChance()
	{
		return _chance;
	}
}