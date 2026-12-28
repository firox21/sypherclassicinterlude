package org.syphercore.gameserver.network.clientpackets.training;

import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.holders.TrainingHolder;
import org.syphercore.gameserver.network.clientpackets.ClientPacket;
import org.syphercore.gameserver.network.serverpackets.training.ExTrainingZone_Leaving;

public class NotifyTrainingRoomEnd extends ClientPacket
{
	@Override
	protected void readImpl()
	{
	}
	
	@Override
	protected void runImpl()
	{
		final Player player = getPlayer();
		if (player == null)
		{
			return;
		}
		
		final TrainingHolder holder = player.getTraingCampInfo();
		if (holder == null)
		{
			return;
		}
		
		if (holder.isTraining())
		{
			holder.setEndTime(System.currentTimeMillis());
			player.setTraingCampInfo(holder);
			player.enableAllSkills();
			player.setInvul(false);
			player.setInvisible(false);
			player.setImmobilized(false);
			player.teleToLocation(player.getLastLocation());
			player.sendPacket(ExTrainingZone_Leaving.STATIC_PACKET);
			holder.setEndTime(System.currentTimeMillis());
			player.setTraingCampInfo(holder);
		}
	}
}
