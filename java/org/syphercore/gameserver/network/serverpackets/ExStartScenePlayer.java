package org.syphercore.gameserver.network.serverpackets;

import org.syphercore.commons.network.WritableBuffer;
import org.syphercore.gameserver.enums.Movie;
import org.syphercore.gameserver.network.GameClient;
import org.syphercore.gameserver.network.ServerPackets;

public class ExStartScenePlayer extends ServerPacket
{
	private final Movie _movie;
	
	public ExStartScenePlayer(Movie movie)
	{
		_movie = movie;
	}
	
	@Override
	public void writeImpl(GameClient client, WritableBuffer buffer)
	{
		ServerPackets.EX_START_SCENE_PLAYER.writeId(this, buffer);
		buffer.writeInt(_movie.getClientId());
	}
}
