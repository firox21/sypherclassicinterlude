package handlers.effecthandlers;

import org.syphercore.gameserver.instancemanager.FortManager;
import org.syphercore.gameserver.model.StatSet;
import org.syphercore.gameserver.model.actor.Creature;
import org.syphercore.gameserver.model.effects.AbstractEffect;
import org.syphercore.gameserver.model.item.instance.Item;
import org.syphercore.gameserver.model.siege.Fort;
import org.syphercore.gameserver.model.skill.Skill;

/**
 * Take Fort effect implementation.
 */
public class TakeFort extends AbstractEffect
{
	public TakeFort(StatSet params)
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
		if (!effector.isPlayer())
		{
			return;
		}
		
		final Fort fort = FortManager.getInstance().getFort(effector);
		if (fort != null)
		{
			fort.endOfSiege(effector.getClan());
		}
	}
}
