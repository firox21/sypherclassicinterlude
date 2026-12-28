package handlers.effecthandlers;

import org.syphercore.gameserver.model.StatSet;
import org.syphercore.gameserver.model.stats.Stat;

public class ReflectMagic extends AbstractStatAddEffect
{
	public ReflectMagic(StatSet params)
	{
		super(params, Stat.VENGEANCE_SKILL_MAGIC_DAMAGE);
	}
}
