package handlers.effecthandlers;

import org.syphercore.gameserver.model.StatSet;
import org.syphercore.gameserver.model.stats.Stat;

public class DragonWeaponDefence extends AbstractStatPercentEffect
{
	public DragonWeaponDefence(StatSet params)
	{
		super(params, Stat.DRAGON_WEAPON_DEFENCE);
	}
}
