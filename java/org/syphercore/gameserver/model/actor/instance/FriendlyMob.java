package org.syphercore.gameserver.model.actor.instance;

import org.syphercore.gameserver.enums.InstanceType;
import org.syphercore.gameserver.model.actor.Attackable;
import org.syphercore.gameserver.model.actor.Creature;
import org.syphercore.gameserver.model.actor.templates.NpcTemplate;

/**
 * This class represents Friendly Mobs lying over the world.<br>
 * These friendly mobs should only attack players with karma > 0 and it is always aggro, since it just attacks players with karma.
 */
public class FriendlyMob extends Attackable
{
	public FriendlyMob(NpcTemplate template)
	{
		super(template);
		setInstanceType(InstanceType.FriendlyMob);
	}
	
	@Override
	public boolean isAutoAttackable(Creature attacker)
	{
		if (attacker.isPlayer())
		{
			return attacker.asPlayer().getReputation() < 0;
		}
		return super.isAutoAttackable(attacker);
	}
	
	@Override
	public boolean isAggressive()
	{
		return true;
	}
}
