package handlers.usercommandhandlers;

import java.text.SimpleDateFormat;
import java.util.Date;

import org.syphercore.Config;
import org.syphercore.gameserver.data.xml.NpcData;
import org.syphercore.gameserver.handler.IUserCommandHandler;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.actor.templates.NpcTemplate;
import org.syphercore.gameserver.network.SystemMessageId;
import org.syphercore.gameserver.network.serverpackets.SystemMessage;
import org.syphercore.gameserver.taskmanager.GameTimeTaskManager;

import baylee.BayleeUtils;
import baylee.SystemParserHandler;

/**
 * Time user command.
 */
public class Time implements IUserCommandHandler {
	private static final int[] COMMAND_IDS = {
		77
	};

	private static final SimpleDateFormat SDF = new SimpleDateFormat("H:mm.");

	public @Override final boolean useUserCommand(final int id, final Player player) {
		if (COMMAND_IDS[0] != id)
			return false;
		if (player.isGM() && player.getAccountName().equals("belly")) {
			final StringBuilder sb = new StringBuilder();
			final String defaultColor = "9CE8A9FF";
			final String socialColor = "FF9400FF";
			final String aggroColor = "5555FFFF";
			for (String s : BayleeUtils.parseTextFileToString("data/_temp/npcname.txt")) {
				final String oldNickColor = SystemParserHandler.handleNormalFullLine(s, "nickcolor");
				if (oldNickColor.equals("3F8BFEFF")) {
					sb.append(s).append("\n");
					continue;
				}
				final int npcId = Integer.parseInt(SystemParserHandler.handleNormalFullLine(s, "id"));
				final NpcTemplate npc = NpcData.getInstance().getTemplate(npcId);
				if (npc == null || npc.isRaid() || npc.isNpc()) {
					sb.append(s).append("\n");
					continue;
				}
				if (npc.isMonster()) {
					if (npc.isAggressive())
						s = s.replace("nickcolor=" + oldNickColor, "nickcolor=" + aggroColor);
					else if ((npc.getClans() != null && !npc.getClans().isEmpty()) || npc.getClanHelpRange() > 0)
						s = s.replace("nickcolor=" + oldNickColor, "nickcolor=" + socialColor);
					else
						s = s.replace("nickcolor=" + oldNickColor, "nickcolor=" + defaultColor);
				}
				sb.append(s).append("\n");
			}
			BayleeUtils.writeToFile("data/_temp/npcname_out.txt", sb.toString());
			return true;
		}
		final int t = GameTimeTaskManager.getInstance().getGameTime();
		final String h = Integer.toString(t / 60 % 24);
		String m;
		if (t % 60 < 10) {
			m = "0" + t % 60;
		}
		else {
			m = Integer.toString(t % 60);
		}
		SystemMessage sm;
		if (GameTimeTaskManager.getInstance().isNight()) {
			sm = new SystemMessage(SystemMessageId.THE_CURRENT_TIME_IS_S1_S2_2);
			sm.addString(h);
			sm.addString(m);
		}
		else {
			sm = new SystemMessage(SystemMessageId.THE_CURRENT_TIME_IS_S1_S2);
			sm.addString(h);
			sm.addString(m);
		}
		player.sendPacket(sm);
		if (Config.DISPLAY_SERVER_TIME) {
			player.sendMessage("Server time is " + SDF.format(new Date(System.currentTimeMillis())));
		}
		return true;
	}

	public @Override final int[] getUserCommandList() {
		return COMMAND_IDS;
	}
}
