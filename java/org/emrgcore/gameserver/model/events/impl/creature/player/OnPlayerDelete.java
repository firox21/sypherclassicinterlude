package org.emrgcore.gameserver.model.events.impl.creature.player;

import org.emrgcore.gameserver.model.events.EventType;
import org.emrgcore.gameserver.model.events.impl.IBaseEvent;
import org.emrgcore.gameserver.network.GameClient;

public class OnPlayerDelete implements IBaseEvent
{
	private final int _objectId;
	private final String _name;
	private final GameClient _client;
	
	public OnPlayerDelete(int objectId, String name, GameClient client)
	{
		_objectId = objectId;
		_name = name;
		_client = client;
	}
	
	public int getObjectId()
	{
		return _objectId;
	}
	
	public String getName()
	{
		return _name;
	}
	
	public GameClient getClient()
	{
		return _client;
	}
	
	@Override
	public EventType getType()
	{
		return EventType.ON_PLAYER_DELETE;
	}
}
