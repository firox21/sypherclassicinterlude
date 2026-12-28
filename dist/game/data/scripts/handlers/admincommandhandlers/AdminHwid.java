package handlers.admincommandhandlers;

import org.syphercore.gameserver.cache.HtmCache;
import org.syphercore.gameserver.handler.IAdminCommandHandler;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.holders.ClientHardwareInfoHolder;
import org.syphercore.gameserver.network.GameClient;
import org.syphercore.gameserver.network.serverpackets.NpcHtmlMessage;

public class AdminHwid implements IAdminCommandHandler
{
	private static final String[] ADMIN_COMMANDS =
	{
		"admin_hwid",
		"admin_hwinfo"
	};
	
	@Override
	public boolean useAdminCommand(String command, Player activeChar)
	{
		if ((activeChar.getTarget() == null) || !activeChar.getTarget().isPlayer())
		{
			return true;
		}
		
		final Player targetPlayer = activeChar.getTarget().asPlayer();
		final GameClient client = targetPlayer.getClient();
		if (client == null)
		{
			return true;
		}
		
		final ClientHardwareInfoHolder info = client.getHardwareInfo();
		if (info == null)
		{
			return true;
		}
		
		final NpcHtmlMessage html = new NpcHtmlMessage(0, 1);
		html.setHtml(HtmCache.getInstance().getHtm(activeChar, "data/html/admin/charhwinfo.htm"));
		html.replace("%name%", targetPlayer.getName());
		html.replace("%macAddress%", info.getMacAddress());
		html.replace("%windowsPlatformId%", info.getWindowsPlatformId());
		html.replace("%windowsMajorVersion%", info.getWindowsMajorVersion());
		html.replace("%windowsMinorVersion%", info.getWindowsMinorVersion());
		html.replace("%windowsBuildNumber%", info.getWindowsBuildNumber());
		html.replace("%cpuName%", info.getCpuName());
		html.replace("%cpuSpeed%", info.getCpuSpeed());
		html.replace("%cpuCoreCount%", info.getCpuCoreCount());
		html.replace("%vgaName%", info.getVgaName());
		html.replace("%vgaDriverVersion%", info.getVgaDriverVersion());
		activeChar.sendPacket(html);
		return true;
	}
	
	@Override
	public String[] getAdminCommandList()
	{
		return ADMIN_COMMANDS;
	}
}