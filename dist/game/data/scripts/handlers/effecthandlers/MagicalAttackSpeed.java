package handlers.effecthandlers;

import org.syphercore.gameserver.model.StatSet;
import org.syphercore.gameserver.model.stats.Stat;

public class MagicalAttackSpeed extends AbstractStatEffect
{
	public MagicalAttackSpeed(StatSet params)
	{
		super(params, Stat.MAGIC_ATTACK_SPEED);
	}
}
