package handlers.bypasshandlers;

import org.syphercore.gameserver.handler.IBypassHandler;
import org.syphercore.gameserver.model.actor.Creature;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.actor.instance.Folk;

public class EnchantSkillList implements IBypassHandler
{
	private static final String[] COMMANDS =
	{
		"EnchantSkillList"
	};
	
	@Override
	public boolean useBypass(String command, Player player, Creature target)
	{
		if (!(target instanceof Folk))
		{
			return false;
		}
		
		// Trainers point to the enchant window of the client.
		((Folk) target).showEnchantSkillList(player);
		return true;
	}
	
	@Override
	public String[] getBypassList()
	{
		return COMMANDS;
	}
}
