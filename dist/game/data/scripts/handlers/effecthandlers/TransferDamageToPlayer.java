package handlers.effecthandlers;

import org.syphercore.gameserver.model.StatSet;
import org.syphercore.gameserver.model.actor.Creature;
import org.syphercore.gameserver.model.item.instance.Item;
import org.syphercore.gameserver.model.skill.Skill;
import org.syphercore.gameserver.model.stats.Stat;

/**
 * Transfer Damage effect implementation.
 */
public class TransferDamageToPlayer extends AbstractStatAddEffect
{
	public TransferDamageToPlayer(StatSet params)
	{
		super(params, Stat.TRANSFER_DAMAGE_TO_PLAYER);
	}
	
	@Override
	public void onExit(Creature effector, Creature effected, Skill skill)
	{
		if (effected.isPlayable() && effector.isPlayer())
		{
			effected.asPlayable().setTransferDamageTo(null);
		}
	}
	
	@Override
	public void onStart(Creature effector, Creature effected, Skill skill, Item item)
	{
		if (effected.isPlayable() && effector.isPlayer())
		{
			effected.asPlayable().setTransferDamageTo(effector.asPlayer());
		}
	}
}