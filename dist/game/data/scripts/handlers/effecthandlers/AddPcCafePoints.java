package handlers.effecthandlers;

import org.syphercore.gameserver.model.StatSet;
import org.syphercore.gameserver.model.actor.Creature;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.effects.AbstractEffect;
import org.syphercore.gameserver.model.item.instance.Item;
import org.syphercore.gameserver.model.skill.Skill;
import org.syphercore.gameserver.network.SystemMessageId;
import org.syphercore.gameserver.network.serverpackets.ExPCCafePointInfo;
import org.syphercore.gameserver.network.serverpackets.SystemMessage;

/**
 * Increase PcCafe points permanently.
 */
public class AddPcCafePoints extends AbstractEffect
{
	private final int _amount;
	
	public AddPcCafePoints(StatSet params)
	{
		_amount = params.getInt("amount", 0);
	}
	
	@Override
	public boolean isInstant()
	{
		return true;
	}
	
	@Override
	public void instant(Creature effector, Creature effected, Skill skill, Item item)
	{
		if (!effected.isPlayer())
		{
			return;
		}
		
		final Player player = effected.asPlayer();
		final int currentPoints = player.getPcCafePoints();
		final int upgradePoints = currentPoints + _amount;
		player.setPcCafePoints(upgradePoints);
		final SystemMessage message = new SystemMessage(SystemMessageId.YOU_EARNED_S1_PA_POINT_S).addInt(_amount);
		player.sendPacket(message);
		player.sendPacket(new ExPCCafePointInfo(currentPoints, upgradePoints, 1));
	}
}
