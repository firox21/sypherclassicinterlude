package handlers.effecthandlers;

import org.syphercore.gameserver.enums.UserInfoType;
import org.syphercore.gameserver.model.StatSet;
import org.syphercore.gameserver.model.actor.Creature;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.effects.AbstractEffect;
import org.syphercore.gameserver.model.item.instance.Item;
import org.syphercore.gameserver.model.skill.Skill;
import org.syphercore.gameserver.network.serverpackets.UserInfo;

/**
 * Vitality Point Up effect implementation.
 */
public class VitalityPointUp extends AbstractEffect
{
	private final int _value;
	
	public VitalityPointUp(StatSet params)
	{
		_value = params.getInt("value", 0);
	}
	
	@Override
	public boolean canStart(Creature effector, Creature effected, Skill skill)
	{
		return (effected != null) && effected.isPlayer();
	}
	
	@Override
	public boolean isInstant()
	{
		return true;
	}
	
	@Override
	public void instant(Creature effector, Creature effected, Skill skill, Item item)
	{
		final Player player = effected.asPlayer();
		if (player == null)
		{
			return;
		}
		
		player.updateVitalityPoints(_value, false, false);
		
		final UserInfo ui = new UserInfo(player);
		ui.addComponentType(UserInfoType.VITA_FAME);
		player.sendPacket(ui);
	}
}
