package org.emrgcore.gameserver.network.serverpackets;

import org.emrgcore.commons.network.WritableBuffer;
import org.emrgcore.gameserver.enums.Movie;
import org.emrgcore.gameserver.network.GameClient;
import org.emrgcore.gameserver.network.ServerPackets;

public class ExStopScenePlayer extends ServerPacket
{
	private final Movie _movie;
	
	public ExStopScenePlayer(Movie movie)
	{
		_movie = movie;
	}
	
	@Override
	public void writeImpl(GameClient client, WritableBuffer buffer)
	{
		ServerPackets.EX_STOP_SCENE_PLAYER.writeId(this, buffer);
		buffer.writeInt(_movie.getClientId());
	}
}