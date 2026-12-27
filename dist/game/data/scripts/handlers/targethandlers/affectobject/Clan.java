package handlers.targethandlers.affectobject;

import org.emrgcore.gameserver.handler.IAffectObjectHandler;
import org.emrgcore.gameserver.model.actor.Creature;
import org.emrgcore.gameserver.model.actor.Player;
import org.emrgcore.gameserver.model.skill.targets.AffectObject;

public class Clan implements IAffectObjectHandler
{
	@Override
	public boolean checkAffectedObject(Creature creature, Creature target)
	{
		if (creature == target)
		{
			return true;
		}
		
		final Player player = creature.asPlayer();
		if (player != null)
		{
			final org.emrgcore.gameserver.model.clan.Clan clan = player.getClan();
			if (clan != null)
			{
				return clan == target.getClan();
			}
		}
		else if (creature.isNpc() && target.isNpc())
		{
			return creature.asNpc().isInMyClan(target.asNpc());
		}
		
		return false;
	}
	
	@Override
	public Enum<AffectObject> getAffectObjectType()
	{
		return AffectObject.CLAN;
	}
}
