package handlers.effecthandlers;

import org.syphercore.gameserver.model.StatSet;
import org.syphercore.gameserver.model.actor.Creature;
import org.syphercore.gameserver.model.effects.AbstractEffect;
import org.syphercore.gameserver.model.skill.Skill;
import org.syphercore.gameserver.model.stats.Stat;

public class MpVampiricAttack extends AbstractEffect
{
	private final double _amount;
	private final double _sum;
	
	public MpVampiricAttack(StatSet params)
	{
		_amount = params.getDouble("amount");
		_sum = _amount * params.getDouble("chance", 30); // Classic: 30% chance.
	}
	
	@Override
	public void pump(Creature effected, Skill skill)
	{
		effected.getStat().mergeAdd(Stat.ABSORB_MANA_DAMAGE_PERCENT, _amount / 100);
		effected.getStat().addToMpVampiricSum(_sum);
	}
}
