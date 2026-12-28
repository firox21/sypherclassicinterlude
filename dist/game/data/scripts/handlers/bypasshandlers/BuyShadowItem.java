package handlers.bypasshandlers;

import org.syphercore.gameserver.handler.IBypassHandler;
import org.syphercore.gameserver.model.actor.Creature;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.actor.instance.Merchant;
import org.syphercore.gameserver.network.serverpackets.NpcHtmlMessage;

public class BuyShadowItem implements IBypassHandler
{
	private static final String[] COMMANDS =
	{
		"BuyShadowItem"
	};
	
	@Override
	public boolean useBypass(String command, Player player, Creature target)
	{
		if (!(target instanceof Merchant))
		{
			return false;
		}
		
		final NpcHtmlMessage html = new NpcHtmlMessage(target.asNpc().getObjectId());
		if (player.getLevel() < 40)
		{
			html.setFile(player, "data/html/common/shadow_item-lowlevel.htm");
		}
		else if ((player.getLevel() >= 40) && (player.getLevel() < 46))
		{
			html.setFile(player, "data/html/common/shadow_item_d.htm");
		}
		else if ((player.getLevel() >= 46) && (player.getLevel() < 52))
		{
			html.setFile(player, "data/html/common/shadow_item_c.htm");
		}
		else if (player.getLevel() >= 52)
		{
			html.setFile(player, "data/html/common/shadow_item_b.htm");
		}
		html.replace("%objectId%", String.valueOf(target.asNpc().getObjectId()));
		player.sendPacket(html);
		
		return true;
	}
	
	@Override
	public String[] getBypassList()
	{
		return COMMANDS;
	}
}
