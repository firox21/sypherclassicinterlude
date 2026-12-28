package org.syphercore.gameserver.network.serverpackets;

import java.util.ArrayList;
import java.util.List;

import org.syphercore.commons.network.WritableBuffer;
import org.syphercore.gameserver.model.olympiad.AbstractOlympiadGame;
import org.syphercore.gameserver.model.olympiad.OlympiadGameClassed;
import org.syphercore.gameserver.model.olympiad.OlympiadGameManager;
import org.syphercore.gameserver.model.olympiad.OlympiadGameNonClassed;
import org.syphercore.gameserver.model.olympiad.OlympiadGameTask;
import org.syphercore.gameserver.network.GameClient;
import org.syphercore.gameserver.network.ServerPackets;

public class ExOlympiadMatchList extends ServerPacket
{
	private final List<OlympiadGameTask> _games = new ArrayList<>();
	
	public ExOlympiadMatchList()
	{
		OlympiadGameTask task;
		for (int i = 0; i < OlympiadGameManager.getInstance().getNumberOfStadiums(); i++)
		{
			task = OlympiadGameManager.getInstance().getOlympiadTask(i);
			if (task != null)
			{
				if (!task.isGameStarted() || task.isBattleFinished())
				{
					continue; // initial or finished state not shown
				}
				_games.add(task);
			}
		}
	}
	
	@Override
	public void writeImpl(GameClient client, WritableBuffer buffer)
	{
		ServerPackets.EX_RECEIVE_OLYMPIAD.writeId(this, buffer);
		buffer.writeInt(0); // Type 0 = Match List, 1 = Match Result
		buffer.writeInt(_games.size());
		buffer.writeInt(0);
		for (OlympiadGameTask curGame : _games)
		{
			final AbstractOlympiadGame game = curGame.getGame();
			if (game != null)
			{
				buffer.writeInt(game.getStadiumId()); // Stadium Id (Arena 1 = 0)
				if (game instanceof OlympiadGameNonClassed)
				{
					buffer.writeInt(1);
				}
				else if (game instanceof OlympiadGameClassed)
				{
					buffer.writeInt(2);
				}
				else
				{
					buffer.writeInt(0);
				}
				buffer.writeInt(curGame.isRunning() ? 2 : 1); // (1 = Standby, 2 = Playing)
				buffer.writeString(game.getPlayerNames()[0]); // Player 1 Name
				buffer.writeString(game.getPlayerNames()[1]); // Player 2 Name
			}
		}
	}
}
