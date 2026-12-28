package handlers.effecthandlers;

import org.syphercore.gameserver.instancemanager.FortManager;
import org.syphercore.gameserver.model.StatSet;
import org.syphercore.gameserver.model.actor.Creature;
import org.syphercore.gameserver.model.clan.Clan;
import org.syphercore.gameserver.model.effects.AbstractEffect;
import org.syphercore.gameserver.model.item.instance.Item;
import org.syphercore.gameserver.model.siege.Fort;
import org.syphercore.gameserver.model.skill.Skill;
import org.syphercore.gameserver.network.SystemMessageId;
import org.syphercore.gameserver.network.serverpackets.SystemMessage;

/**
 * Take Fort Start effect implementation.
 */
public class TakeFortStart extends AbstractEffect
{
	public TakeFortStart(StatSet params)
	{
	}
	
	@Override
	public boolean isInstant()
	{
		return true;
	}
	
	@Override
	public void instant(Creature effector, Creature effected, Skill skill, Item item)
	{
		if (effector.isPlayer())
		{
			final Fort fort = FortManager.getInstance().getFort(effector);
			final Clan clan = effector.getClan();
			if ((fort != null) && (clan != null))
			{
				fort.getSiege().announceToPlayer(new SystemMessage(SystemMessageId.S1_CLAN_IS_TRYING_TO_DISPLAY_A_FLAG), clan.getName());
			}
		}
	}
}
