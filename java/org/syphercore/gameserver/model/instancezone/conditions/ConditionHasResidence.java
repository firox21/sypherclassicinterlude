package org.syphercore.gameserver.model.instancezone.conditions;

import org.syphercore.gameserver.enums.ResidenceType;
import org.syphercore.gameserver.model.StatSet;
import org.syphercore.gameserver.model.actor.Npc;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.clan.Clan;
import org.syphercore.gameserver.model.instancezone.InstanceTemplate;

/**
 * Instance residence condition
 */
public class ConditionHasResidence extends Condition
{
	public ConditionHasResidence(InstanceTemplate template, StatSet parameters, boolean onlyLeader, boolean showMessageAndHtml)
	{
		super(template, parameters, onlyLeader, showMessageAndHtml);
	}
	
	@Override
	protected boolean test(Player player, Npc npc)
	{
		final Clan clan = player.getClan();
		if (clan == null)
		{
			return false;
		}
		
		boolean test = false;
		final StatSet params = getParameters();
		final int id = params.getInt("id");
		final ResidenceType type = params.getEnum("type", ResidenceType.class);
		switch (type)
		{
			case CASTLE:
			{
				test = clan.getCastleId() == id;
				break;
			}
			case FORTRESS:
			{
				test = clan.getFortId() == id;
				break;
			}
			case CLANHALL:
			{
				test = clan.getHideoutId() == id;
				break;
			}
		}
		return test;
	}
}