package handlers.bypasshandlers;

import org.emrgcore.gameserver.enums.HtmlActionScope;
import org.emrgcore.gameserver.handler.IBypassHandler;
import org.emrgcore.gameserver.model.actor.Creature;
import org.emrgcore.gameserver.model.actor.Player;
import org.emrgcore.gameserver.network.serverpackets.TutorialCloseHtml;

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
