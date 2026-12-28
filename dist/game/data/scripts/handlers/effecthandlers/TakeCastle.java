package handlers.effecthandlers;

import org.syphercore.gameserver.enums.CastleSide;
import org.syphercore.gameserver.instancemanager.CastleManager;
import org.syphercore.gameserver.model.StatSet;
import org.syphercore.gameserver.model.actor.Creature;
import org.syphercore.gameserver.model.effects.AbstractEffect;
import org.syphercore.gameserver.model.item.instance.Item;
import org.syphercore.gameserver.model.siege.Castle;
import org.syphercore.gameserver.model.skill.Skill;

/**
 * Take Castle effect implementation.
 */
public class TakeCastle extends AbstractEffect
{
	public TakeCastle(StatSet params)
	{
		params.getEnum("side", CastleSide.class);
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
		
		final Castle castle = CastleManager.getInstance().getCastle(effector);
		castle.engrave(effector.getClan(), effected);
	}
}
