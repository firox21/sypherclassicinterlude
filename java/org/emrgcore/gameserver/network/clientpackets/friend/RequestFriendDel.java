package org.emrgcore.gameserver.network.clientpackets.friend;

import java.sql.Connection;
import java.sql.PreparedStatement;

import org.emrgcore.commons.database.DatabaseFactory;
import org.emrgcore.gameserver.data.sql.CharInfoTable;
import org.emrgcore.gameserver.model.World;
import org.emrgcore.gameserver.model.actor.Player;
import org.emrgcore.gameserver.network.PacketLogger;
import org.emrgcore.gameserver.network.SystemMessageId;
import org.emrgcore.gameserver.network.clientpackets.ClientPacket;
import org.emrgcore.gameserver.network.serverpackets.SystemMessage;
import org.emrgcore.gameserver.network.serverpackets.friend.FriendRemove;

public class RequestFriendDel extends ClientPacket
{
	private String _name;
	
	@Override
	protected void readImpl()
	{
		_name = readString();
	}
	
	@Override
	protected void runImpl()
	{
		SystemMessage sm;
		
		final Player player = getPlayer();
		if (player == null)
		{
			return;
		}
		
		final int id = CharInfoTable.getInstance().getIdByName(_name);
		if (id == -1)
		{
			sm = new SystemMessage(SystemMessageId.C1_IS_NOT_ON_YOUR_FRIEND_LIST);
			sm.addString(_name);
			player.sendPacket(sm);
			return;
		}
		
		if (!player.getFriendList().contains(id))
		{
			sm = new SystemMessage(SystemMessageId.C1_IS_NOT_ON_YOUR_FRIEND_LIST);
			sm.addString(_name);
			player.sendPacket(sm);
			return;
		}
		
		try (Connection con = DatabaseFactory.getConnection();
			PreparedStatement statement = con.prepareStatement("DELETE FROM character_friends WHERE (charId=? AND friendId=?) OR (charId=? AND friendId=?)"))
		{
			statement.setInt(1, player.getObjectId());
			statement.setInt(2, id);
			statement.setInt(3, id);
			statement.setInt(4, player.getObjectId());
			statement.execute();
			
			// Player deleted from your friend list
			sm = new SystemMessage(SystemMessageId.S1_HAS_BEEN_REMOVED_FROM_YOUR_FRIENDS_LIST_2);
			sm.addString(_name);
			player.sendPacket(sm);
			
			player.getFriendList().remove(Integer.valueOf(id));
			player.sendPacket(new FriendRemove(_name, 1));
			
			final Player target = World.getInstance().getPlayer(_name);
			if (target != null)
			{
				target.getFriendList().remove(Integer.valueOf(player.getObjectId()));
				target.sendPacket(new FriendRemove(player.getName(), 1));
			}
			
			CharInfoTable.getInstance().removeFriendMemo(player.getObjectId(), id);
		}
		catch (Exception e)
		{
			PacketLogger.warning("Could not del friend objectid: " + e.getMessage());
		}
	}
}
