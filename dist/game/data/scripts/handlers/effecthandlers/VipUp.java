package handlers.effecthandlers;

import org.syphercore.gameserver.enums.ChatType;
import org.syphercore.gameserver.model.StatSet;
import org.syphercore.gameserver.model.actor.Creature;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.effects.AbstractEffect;
import org.syphercore.gameserver.model.item.instance.Item;
import org.syphercore.gameserver.model.skill.Skill;
import org.syphercore.gameserver.network.serverpackets.CreatureSay;

public class VipUp extends AbstractEffect
{
	private final long _amount;
	
	public VipUp(StatSet params)
	{
		_amount = params.getLong("amount", 0L);
	}
	
	@Override
	public boolean isInstant()
	{
		return true;
	}
	
	@Override
	public void instant(Creature effector, Creature effected, Skill skill, Item item)
	{
		if (effected == null)
		{
			return;
		}
		
		final Player player = effected.asPlayer();
		if (player == null)
		{
			return;
		}
		
		player.updateVipPoints(_amount);
		player.sendPacket(new CreatureSay(player, ChatType.WHISPER, "VIP System", "Your VIP points have been increased giving you 30 days of VIP."));
	}
}
