package handlers.effecthandlers;

import org.syphercore.gameserver.instancemanager.PunishmentManager;
import org.syphercore.gameserver.model.StatSet;
import org.syphercore.gameserver.model.actor.Creature;
import org.syphercore.gameserver.model.effects.AbstractEffect;
import org.syphercore.gameserver.model.effects.EffectFlag;
import org.syphercore.gameserver.model.item.instance.Item;
import org.syphercore.gameserver.model.punishment.PunishmentAffect;
import org.syphercore.gameserver.model.punishment.PunishmentTask;
import org.syphercore.gameserver.model.punishment.PunishmentType;
import org.syphercore.gameserver.model.skill.Skill;

/**
 * Block Chat effect implementation.
 */
public class BlockChat extends AbstractEffect
{
	public BlockChat(StatSet params)
	{
	}
	
	@Override
	public boolean canStart(Creature effector, Creature effected, Skill skill)
	{
		return (effected != null) && effected.isPlayer();
	}
	
	@Override
	public long getEffectFlags()
	{
		return EffectFlag.CHAT_BLOCK.getMask();
	}
	
	@Override
	public void onStart(Creature effector, Creature effected, Skill skill, Item item)
	{
		PunishmentManager.getInstance().startPunishment(new PunishmentTask(0, effected.getObjectId(), PunishmentAffect.CHARACTER, PunishmentType.CHAT_BAN, 0, "Chat banned bot report", "system", true));
	}
	
	@Override
	public void onExit(Creature effector, Creature effected, Skill skill)
	{
		PunishmentManager.getInstance().stopPunishment(effected.getObjectId(), PunishmentAffect.CHARACTER, PunishmentType.CHAT_BAN);
	}
}
