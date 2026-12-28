package org.syphercore.gameserver.network.clientpackets;

import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.network.SystemMessageId;
import org.syphercore.gameserver.network.serverpackets.TargetUnselected;

public class RequestTargetCanceld extends ClientPacket
{
	private boolean _targetLost;
	
	@Override
	protected void readImpl()
	{
		_targetLost = readShort() != 0;
	}
	
	@Override
	protected void runImpl()
	{
		final Player player = getPlayer();
		if (player == null)
		{
			return;
		}
		
		if (player.isLockedTarget())
		{
			player.sendPacket(SystemMessageId.FAILED_TO_REMOVE_ENMITY);
			return;
		}
		
		if (player.getQueuedSkill() != null)
		{
			player.setQueuedSkill(null, null, false, false);
		}
		
		if (player.isCastingNow())
		{
			player.abortAllSkillCasters();
		}
		
		if (_targetLost)
		{
			player.setTarget(null);
		}
		
		if (player.isInAirShip())
		{
			player.broadcastPacket(new TargetUnselected(player));
		}
	}
}
