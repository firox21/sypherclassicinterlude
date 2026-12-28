package org.syphercore.gameserver.model.holders;

import java.util.ArrayList;
import java.util.List;

public class DropGroupHolder
{
	private final List<DropHolder> _dropList = new ArrayList<>();
	private final double _chance;
	
	public DropGroupHolder(double chance)
	{
		_chance = chance;
	}
	
	public List<DropHolder> getDropList()
	{
		return _dropList;
	}
	
	public void addDrop(DropHolder holder)
	{
		_dropList.add(holder);
	}
	
	public double getChance()
	{
		return _chance;
	}
	
	/**
	 * Sorts the drop list by chance in ascending order (low to high).
	 */
	public void sortByChance()
	{
		_dropList.sort((d1, d2) -> Double.compare(d1.getChance(), d2.getChance()));
	}
}
