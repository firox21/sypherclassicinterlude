package handlers.bypasshandlers;

import org.syphercore.gameserver.handler.IBypassHandler;
import org.syphercore.gameserver.model.actor.Creature;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.actor.instance.Folk;

public class SkillList implements IBypassHandler
{
	private static final String[] COMMANDS =
	{
		"SkillList"
	};
	
	@Override
	public boolean useBypass(String command, Player player, Creature target)
	{
		if ((target == null) || !target.isNpc())
		{
			return false;
		}
		Folk.showSkillList(player, target.asNpc(), player.getClassId());
		return true;
	}
	
	@Override
	public String[] getBypassList()
	{
		return COMMANDS;
	}
}
