package handlers.effecthandlers;

import org.emrgcore.gameserver.instancemanager.PunishmentManager;
import org.emrgcore.gameserver.model.StatSet;
import org.emrgcore.gameserver.model.actor.Creature;
import org.emrgcore.gameserver.model.effects.AbstractEffect;
import org.emrgcore.gameserver.model.item.instance.Item;
import org.emrgcore.gameserver.model.punishment.PunishmentAffect;
import org.emrgcore.gameserver.model.punishment.PunishmentTask;
import org.emrgcore.gameserver.model.punishment.PunishmentType;
import org.emrgcore.gameserver.model.skill.Skill;

/**
 * Block Party effect implementation.
 */
public class BlockParty extends AbstractEffect
{
	public BlockParty(StatSet params)
	{
	}
	
	@Override
	public boolean canStart(Creature effector, Creature effected, Skill skill)
	{
		return (effected != null) && effected.isPlayer();
	}
	
	@Override
	public void onStart(Creature effector, Creature effected, Skill skill, Item item)
	{
		PunishmentManager.getInstance().startPunishment(new PunishmentTask(0, effected.getObjectId(), PunishmentAffect.CHARACTER, PunishmentType.PARTY_BAN, 0, "Party banned by bot report", "system", true));
	}
	
	@Override
	public void onExit(Creature effector, Creature effected, Skill skill)
	{
		PunishmentManager.getInstance().stopPunishment(effected.getObjectId(), PunishmentAffect.CHARACTER, PunishmentType.PARTY_BAN);
	}
}
