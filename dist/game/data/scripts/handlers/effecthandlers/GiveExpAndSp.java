package handlers.effecthandlers;

import org.emrgcore.gameserver.model.StatSet;
import org.emrgcore.gameserver.model.actor.Creature;
import org.emrgcore.gameserver.model.actor.stat.PlayerStat;
import org.emrgcore.gameserver.model.effects.AbstractEffect;
import org.emrgcore.gameserver.model.item.instance.Item;
import org.emrgcore.gameserver.model.skill.Skill;
import org.emrgcore.gameserver.network.SystemMessageId;
import org.emrgcore.gameserver.network.serverpackets.SystemMessage;

/**
 * Give XP and SP effect implementation.
 */
public class GiveExpAndSp extends AbstractEffect
{
	private final int _xp;
	private final int _sp;
	
	public GiveExpAndSp(StatSet params)
	{
		_xp = params.getInt("xp", 0);
		_sp = params.getInt("sp", 0);
	}
	
	@Override
	public boolean isInstant()
	{
		return true;
	}
	
	@Override
	public void instant(Creature effector, Creature effected, Skill skill, Item item)
	{
		if (!effector.isPlayer() || !effected.isPlayer() || effected.isAlikeDead())
		{
			return;
		}
		
		if ((_sp != 0) && (_xp != 0))
		{
			final PlayerStat stat = effector.asPlayer().getStat();
			stat.addExp(_xp);
			stat.addSp(_sp);
			
			final SystemMessage sm = new SystemMessage(SystemMessageId.YOU_HAVE_ACQUIRED_S1_XP_BONUS_S2_AND_S3_SP_BONUS_S4);
			sm.addLong(_xp);
			sm.addLong(0);
			sm.addLong(_sp);
			sm.addLong(0);
			effector.sendPacket(sm);
		}
	}
}