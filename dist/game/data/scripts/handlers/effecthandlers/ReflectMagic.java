package handlers.effecthandlers;

import org.emrgcore.gameserver.model.StatSet;
import org.emrgcore.gameserver.model.stats.Stat;

public class ReflectMagic extends AbstractStatAddEffect
{
	public ReflectMagic(StatSet params)
	{
		super(params, Stat.VENGEANCE_SKILL_MAGIC_DAMAGE);
	}
}
