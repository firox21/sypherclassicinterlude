package org.syphercore.gameserver.model.matching;

public class MatchingRoomHistory
{
	private final String _title;
	private final String _leader;
	
	public MatchingRoomHistory(String title, String leader)
	{
		_title = title;
		_leader = leader;
	}
	
	public String getTitle()
	{
		return _title;
	}
	
	public String getLeader()
	{
		return _leader;
	}
}
