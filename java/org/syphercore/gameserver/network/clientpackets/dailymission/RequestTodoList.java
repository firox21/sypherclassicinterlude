package org.syphercore.gameserver.network.clientpackets.dailymission;

import org.syphercore.gameserver.data.xml.DailyMissionData;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.network.clientpackets.ClientPacket;
import org.syphercore.gameserver.network.serverpackets.ActionFailed;
import org.syphercore.gameserver.network.serverpackets.dailymission.ExOneDayReceiveRewardList;

public class RequestTodoList extends ClientPacket
{
	private int _tab;
	@SuppressWarnings("unused")
	private boolean _showAllLevels;
	
	@Override
	protected void readImpl()
	{
		_tab = readByte(); // Daily Reward = 9, Event = 1, Instance Zone = 2
		_showAllLevels = readByte() == 1; // Disabled = 0, Enabled = 1
	}
	
	@Override
	protected void runImpl()
	{
		final Player player = getPlayer();
		if (player == null)
		{
			return;
		}
		
		switch (_tab)
		{
			// case 1:
			// {
			// player.sendPacket(new ExTodoListInzone());
			// break;
			// }
			// case 2:
			// {
			// player.sendPacket(new ExTodoListInzone());
			// break;
			// }
			case 9: // Daily Rewards
			{
				if (!DailyMissionData.getInstance().isAvailable())
				{
					player.sendMessage("Daily Missions are currently disabled for launch.");
					player.sendPacket(ActionFailed.STATIC_PACKET);
					return;
				}
				// Initial EW request should be false
				player.sendPacket(new ExOneDayReceiveRewardList(player, true));
				break;
			}
		}
	}
}
