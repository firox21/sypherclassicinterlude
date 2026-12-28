package org.syphercore.gameserver.script;

public interface EngineInterface
{
	void addEventDrop(int[] items, int[] count, double chance, DateRange range);
	
	void onPlayerLogin(String message, DateRange range);
}
