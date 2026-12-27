package org.emrgcore.gameserver.model.actor.instance;

import org.emrgcore.gameserver.enums.InstanceType;
import org.emrgcore.gameserver.model.actor.Creature;
import org.emrgcore.gameserver.model.actor.Npc;
import org.emrgcore.gameserver.model.actor.Player;
import org.emrgcore.gameserver.model.actor.templates.NpcTemplate;
import org.emrgcore.gameserver.network.serverpackets.commission.ExShowCommission;

public class CommissionManager extends Npc
{
	public CommissionManager(NpcTemplate template)
	{
		super(template);
		setInstanceType(InstanceType.CommissionManager);
	}
	
	@Override
	public boolean isAutoAttackable(Creature attacker)
	{
		if (attacker.isMonster())
		{
			return true;
		}
		return super.isAutoAttackable(attacker);
	}
	
	@Override
	public void onBypassFeedback(Player player, String command)
	{
		if (command.equalsIgnoreCase("show_commission"))
		{
			player.sendPacket(ExShowCommission.STATIC_PACKET);
		}
		else
		{
			super.onBypassFeedback(player, command);
		}
	}
}
