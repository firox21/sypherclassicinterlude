package org.syphercore.gameserver.model.interfaces;

import java.util.List;

import org.syphercore.gameserver.model.zone.type.BannedSpawnTerritory;
import org.syphercore.gameserver.model.zone.type.SpawnTerritory;

public interface ITerritorized
{
	void addTerritory(SpawnTerritory territory);
	
	List<SpawnTerritory> getTerritories();
	
	void addBannedTerritory(BannedSpawnTerritory territory);
	
	List<BannedSpawnTerritory> getBannedTerritories();
}
