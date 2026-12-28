package handlers.bypasshandlers;

import java.util.HashSet;
import java.util.Set;

import org.syphercore.gameserver.cache.HtmCache;
import org.syphercore.gameserver.handler.IBypassHandler;
import org.syphercore.gameserver.model.actor.Creature;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.actor.instance.Teleporter;
import org.syphercore.gameserver.network.serverpackets.NpcHtmlMessage;

public class Link implements IBypassHandler
{
	private static final String[] COMMANDS =
	{
		"Link"
	};
	
	private static final Set<String> VALID_LINKS = new HashSet<>();
	static
	{
		VALID_LINKS.add("common/craft_01.htm");
		VALID_LINKS.add("common/craft_02.htm");
		VALID_LINKS.add("common/skill_enchant_help_01.htm");
		VALID_LINKS.add("common/skill_enchant_help_02.htm");
		VALID_LINKS.add("common/skill_enchant_help_03.htm");
		VALID_LINKS.add("common/weapon_sa_01.htm");
		VALID_LINKS.add("default/BlessingOfProtection.htm");
		VALID_LINKS.add("default/SupportMagic.htm");
		VALID_LINKS.add("fisherman/exchange_old_items.htm");
		VALID_LINKS.add("fisherman/fish_appearance_exchange.htm");
		VALID_LINKS.add("fisherman/fishing_manual001.htm");
		VALID_LINKS.add("fisherman/fishing_manual002.htm");
		VALID_LINKS.add("fisherman/fishing_manual003.htm");
		VALID_LINKS.add("fisherman/fishing_manual004.htm");
		VALID_LINKS.add("fisherman/fishing_manual008.htm");
		VALID_LINKS.add("fisherman/fishing_manual009.htm");
		VALID_LINKS.add("fisherman/fishing_manual010.htm");
		VALID_LINKS.add("fisherman/fishing_championship.htm");
		VALID_LINKS.add("fortress/foreman.htm");
		VALID_LINKS.add("petmanager/evolve.htm");
		VALID_LINKS.add("petmanager/exchange.htm");
		VALID_LINKS.add("petmanager/instructions.htm");
		VALID_LINKS.add("seven_signs/blkmrkt_1.htm");
		VALID_LINKS.add("seven_signs/blkmrkt_2.htm");
		VALID_LINKS.add("seven_signs/mammblack_1a.htm");
		VALID_LINKS.add("seven_signs/mammblack_1b.htm");
		VALID_LINKS.add("seven_signs/mammblack_1c.htm");
		VALID_LINKS.add("seven_signs/mammblack_2a.htm");
		VALID_LINKS.add("seven_signs/mammblack_2b.htm");
		VALID_LINKS.add("seven_signs/mammmerch_1.htm");
		VALID_LINKS.add("seven_signs/mammmerch_1a.htm");
		VALID_LINKS.add("seven_signs/mammmerch_1b.htm");
		VALID_LINKS.add("warehouse/clanwh.htm");
		VALID_LINKS.add("warehouse/privatewh.htm");
		VALID_LINKS.add("adventurer_guildsman/AboutHighLevelGuilds.htm");
		VALID_LINKS.add("adventurer_guildsman/AboutNewLifeCrystals.htm");
	}
	
	@Override
	public boolean useBypass(String command, Player player, Creature target)
	{
		final String htmlPath = command.substring(4).trim();
		if (htmlPath.isEmpty())
		{
			LOGGER.warning(player + " sent empty link html!");
			return false;
		}
		
		if (htmlPath.contains(".."))
		{
			LOGGER.warning(player + " sent invalid link html: " + htmlPath);
			return false;
		}
		
		String content = VALID_LINKS.contains(htmlPath) ? HtmCache.getInstance().getHtm(player, "data/html/" + htmlPath) : null;
		// Precaution.
		if (htmlPath.startsWith("teleporter/") && !(player.getTarget() instanceof Teleporter))
		{
			content = null;
		}
		
		final NpcHtmlMessage html = new NpcHtmlMessage(target != null ? target.getObjectId() : 0);
		if (content != null)
		{
			html.setHtml(content.replace("%objectId%", String.valueOf(target != null ? target.getObjectId() : 0)));
		}
		player.sendPacket(html);
		return true;
	}
	
	@Override
	public String[] getBypassList()
	{
		return COMMANDS;
	}
}
