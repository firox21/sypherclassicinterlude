package handlers.bypasshandlers;

import org.syphercore.gameserver.enums.HtmlActionScope;
import org.syphercore.gameserver.handler.IBypassHandler;
import org.syphercore.gameserver.model.actor.Creature;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.network.serverpackets.TutorialCloseHtml;

public class TutorialClose implements IBypassHandler
{
	private static final String[] COMMANDS =
	{
		"tutorial_close",
	};
	
	@Override
	public boolean useBypass(String command, Player player, Creature target)
	{
		player.sendPacket(TutorialCloseHtml.STATIC_PACKET);
		player.clearHtmlActions(HtmlActionScope.TUTORIAL_HTML);
		return false;
	}
	
	@Override
	public String[] getBypassList()
	{
		return COMMANDS;
	}
}
