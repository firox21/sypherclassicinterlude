package org.emrgcore.gameserver.model.holders;

import java.util.HashMap;
import java.util.Map;

import org.emrgcore.gameserver.model.Location;
import org.emrgcore.gameserver.model.actor.Npc;
import org.emrgcore.gameserver.model.interfaces.ILocational;

/**
 * Holds depending between NPCs spawn point and route
 */
public class NpcRoutesHolder
{
	private final Map<String, String> _correspondences;
	
	public NpcRoutesHolder()
	{
		_correspondences = new HashMap<>();
	}
	
	/**
	 * Add correspondence between specific route and specific spawn point
	 * @param routeName name of route
	 * @param loc Location of spawn point
	 */
	public void addRoute(String routeName, Location loc)
	{
		_correspondences.put(getUniqueKey(loc), routeName);
	}
	
	/**
	 * @param npc
	 * @return route name for given NPC.
	 */
	public String getRouteName(Npc npc)
	{
		if (npc.getSpawn() != null)
		{
			final String key = getUniqueKey(npc.getSpawn().getLocation());
			return _correspondences.containsKey(key) ? _correspondences.get(key) : "";
		}
		return "";
	}
	
	/**
	 * @param loc
	 * @return unique text string for given Location.
	 */
	private String getUniqueKey(ILocational loc)
	{
		return (loc.getX() + "-" + loc.getY() + "-" + loc.getZ());
	}
}
