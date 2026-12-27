package handlers.effecthandlers;

import org.emrgcore.gameserver.model.StatSet;
import org.emrgcore.gameserver.model.stats.Stat;

public class MagicalAttackSpeed extends AbstractStatEffect
{
	public MagicalAttackSpeed(StatSet params)
	{
		super(params, Stat.MAGIC_ATTACK_SPEED);
	}
}
