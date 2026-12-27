package org.emrgcore.gameserver.network.clientpackets.dailymission;

import java.util.Collection;

import org.emrgcore.commons.threads.ThreadPool;
import org.emrgcore.gameserver.data.xml.DailyMissionData;
import org.emrgcore.gameserver.model.DailyMissionDataHolder;
import org.emrgcore.gameserver.model.actor.Player;
import org.emrgcore.gameserver.model.actor.request.RewardRequest;
import org.emrgcore.gameserver.network.clientpackets.ClientPacket;
import org.emrgcore.gameserver.network.serverpackets.dailymission.ExConnectedTimeAndGettableReward;
import org.emrgcore.gameserver.network.serverpackets.dailymission.ExOneDayReceiveRewardList;

public class RequestOneDayRewardReceive extends ClientPacket
{
	private int _id;
	
	@Override
	protected void readImpl()
	{
		_id = readShort();
	}
	
	@Override
	protected void runImpl()
	{
		if (!getClient().getFloodProtectors().canPerformPlayerAction())
		{
			return;
		}
		
		final Player player = getPlayer();
		if (player == null)
		{
			return;
		}
		
		if (player.hasRequest(RewardRequest.class))
		{
			return;
		}
		player.addRequest(new RewardRequest(player));
		
		final Collection<DailyMissionDataHolder> rewards = DailyMissionData.getInstance().getDailyMissionData(_id);
		if ((rewards == null) || rewards.isEmpty())
		{
			player.removeRequest(RewardRequest.class);
			return;
		}
		
		for (DailyMissionDataHolder holder : rewards)
		{
			if (holder.isDisplayable(player))
			{
				holder.requestReward(player);
			}
		}
		
		player.sendPacket(new ExOneDayReceiveRewardList(player, true));
		player.sendPacket(new ExConnectedTimeAndGettableReward(player));
		
		ThreadPool.schedule(() -> player.removeRequest(RewardRequest.class), 300);
	}
}
