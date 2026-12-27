package handlers.effecthandlers;

import org.emrgcore.gameserver.enums.CastleSide;
import org.emrgcore.gameserver.instancemanager.CastleManager;
import org.emrgcore.gameserver.model.StatSet;
import org.emrgcore.gameserver.model.actor.Creature;
import org.emrgcore.gameserver.model.effects.AbstractEffect;
import org.emrgcore.gameserver.model.item.instance.Item;
import org.emrgcore.gameserver.model.siege.Castle;
import org.emrgcore.gameserver.model.skill.Skill;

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
