package org.emrgcore.gameserver.network.clientpackets.training;

import org.emrgcore.gameserver.model.actor.Player;
import org.emrgcore.gameserver.model.holders.TrainingHolder;
import org.emrgcore.gameserver.network.clientpackets.ClientPacket;
import org.emrgcore.gameserver.network.serverpackets.training.ExTrainingZone_Leaving;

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
