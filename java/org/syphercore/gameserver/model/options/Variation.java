package org.syphercore.gameserver.model.options;

import java.util.EnumMap;
import java.util.Map;
import java.util.logging.Logger;

public class Variation
{
	private static final Logger LOGGER = Logger.getLogger(Variation.class.getSimpleName());
	
	private final int _mineralId;
	private final Map<VariationWeaponType, OptionDataGroup[]> _effects = new EnumMap<>(VariationWeaponType.class);
	
	public Variation(int mineralId)
	{
		_mineralId = mineralId;
	}
	
	public int getMineralId()
	{
		return _mineralId;
	}
	
	public void setEffectGroup(VariationWeaponType type, int order, OptionDataGroup group)
	{
		final OptionDataGroup[] effects = _effects.computeIfAbsent(type, k -> new OptionDataGroup[2]);
		effects[order] = group;
	}
	
	public Options getRandomEffect(VariationWeaponType type, int order)
	{
		final OptionDataGroup[] effects = _effects.get(type);
		if ((effects == null) || (effects[order] == null))
		{
			LOGGER.warning("Null effect: " + type + ", " + order);
			return null;
		}
		return effects[order].getRandomEffect();
	}
}