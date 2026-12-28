package handlers.effecthandlers;

import org.syphercore.gameserver.model.Party;
import org.syphercore.gameserver.model.StatSet;
import org.syphercore.gameserver.model.actor.Creature;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.effects.AbstractEffect;
import org.syphercore.gameserver.model.item.instance.Item;
import org.syphercore.gameserver.model.skill.Skill;

/**
 * GM Effect: Call Target's Party around target effect implementation.
 */
public class CallTargetParty extends AbstractEffect
{
	public CallTargetParty(StatSet params)
	{
	}
	
	@Override
	public boolean isInstant()
	{
		return true;
	}
	
	@Override
	public void instant(Creature effector, Creature effected, Skill skill, Item item)
	{
		final Player player = effected.asPlayer();
		if ((player == null))
		{
			return;
		}
		
		final Party party = player.getParty();
		if (party != null)
		{
			for (Player member : party.getMembers())
			{
				if ((member != player) && CallPc.checkSummonTargetStatus(member, effector))
				{
					member.teleToLocation(player.getLocation(), true);
				}
			}
		}
	}
}
