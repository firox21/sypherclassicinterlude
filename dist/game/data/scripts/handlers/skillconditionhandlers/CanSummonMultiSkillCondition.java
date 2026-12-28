package handlers.skillconditionhandlers;

import org.syphercore.gameserver.model.StatSet;
import org.syphercore.gameserver.model.WorldObject;
import org.syphercore.gameserver.model.actor.Creature;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.skill.ISkillCondition;
import org.syphercore.gameserver.model.skill.Skill;
import org.syphercore.gameserver.network.SystemMessageId;

public class CanSummonMultiSkillCondition implements ISkillCondition
{
	private final int _summonPoints;
	
	public CanSummonMultiSkillCondition(StatSet params)
	{
		_summonPoints = params.getInt("summonPoints");
	}
	
	@Override
	public boolean canUse(Creature caster, Skill skill, WorldObject target)
	{
		final Player player = caster.asPlayer();
		if ((player == null) || player.isSpawnProtected() || player.isTeleportProtected())
		{
			return false;
		}
		
		boolean canSummon = true;
		
		final int servitorSize = player.getServitors().size();
		if ((servitorSize == 1) && (player.getSummonPoints() == 0))
		{
			canSummon = false;
		}
		else if (servitorSize > 4)
		{
			canSummon = false;
		}
		else if (player.isFlyingMounted() || player.isMounted() || player.inObserverMode() || player.isTeleporting())
		{
			canSummon = false;
		}
		else if (player.isInAirShip())
		{
			player.sendPacket(SystemMessageId.A_SERVITOR_CANNOT_BE_SUMMONED_WHILE_ON_AN_AIRSHIP);
			canSummon = false;
		}
		else if ((player.getSummonPoints() + _summonPoints) > player.getMaxSummonPoints())
		{
			canSummon = false;
		}
		
		return canSummon;
	}
}
