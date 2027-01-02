package org.syphercore.gameserver.network.clientpackets;

import java.util.StringTokenizer;

import org.syphercore.Config;
import org.syphercore.commons.util.CommonUtil;
import org.syphercore.gameserver.ai.CtrlIntention;
import org.syphercore.gameserver.data.xml.MultisellData;
import org.syphercore.gameserver.handler.AdminCommandHandler;
import org.syphercore.gameserver.handler.BypassHandler;
import org.syphercore.gameserver.handler.CommunityBoardHandler;
import org.syphercore.gameserver.handler.IBypassHandler;
import org.syphercore.gameserver.instancemanager.CaptchaManager;
import org.syphercore.gameserver.instancemanager.FishingChampionshipManager;
import org.syphercore.gameserver.model.BuffLock;
import org.syphercore.gameserver.model.World;
import org.syphercore.gameserver.model.WorldObject;
import org.syphercore.gameserver.model.actor.Npc;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.events.EventDispatcher;
import org.syphercore.gameserver.model.events.EventType;
import org.syphercore.gameserver.model.events.impl.creature.npc.OnNpcManorBypass;
import org.syphercore.gameserver.model.events.impl.creature.npc.OnNpcMenuSelect;
import org.syphercore.gameserver.model.events.impl.creature.player.OnPlayerBypass;
import org.syphercore.gameserver.model.events.returns.TerminateReturn;
import org.syphercore.gameserver.model.item.instance.Item;
import org.syphercore.gameserver.model.olympiad.Hero;
import org.syphercore.gameserver.network.Disconnection;
import org.syphercore.gameserver.network.PacketLogger;
import org.syphercore.gameserver.network.serverpackets.ExShowScreenMessage;
import org.syphercore.gameserver.network.serverpackets.ActionFailed;
import org.syphercore.gameserver.network.serverpackets.LeaveWorld;
import org.syphercore.gameserver.network.serverpackets.NpcHtmlMessage;
import org.syphercore.gameserver.util.Util;

/**
 * RequestBypassToServer client packet implementation.
 *
 */
public class RequestBypassToServer extends ClientPacket {
	// FIXME: This is for compatibility, will be changed when bypass functionality got an overhaul by NosBit
	private static final String[] _possibleNonHtmlCommands = {
		"_bbs", "bypass _bbs", "bbs", "_mail", "_friend", "_match", "_diary", "_olympiad?command", "menu_select", "manor_menu_select", "pccafe", "report", "interface_fishing_ranking", "autopotion ", "autoaugment ", "panel "
	};

	// S
	private String _command;

	protected @Override void readImpl() {
		_command = readString();
	}

	protected @Override void runImpl() {
		final Player player = getPlayer();
		if (player == null)
			return;

		if (_command.isEmpty()) {
			PacketLogger.warning(player + " sent empty bypass!");
			Disconnection.of(getClient(), player).defaultSequence(LeaveWorld.STATIC_PACKET);
			return;
		}

		// The client reports when its auto macro starts and stops (yellow name). Handled ahead of the flood protector, so a stop is never dropped.
		if (_command.startsWith("automacro "))
		{
			// "pvp": the client refused to turn one on because the player is flagged or red.
			if (_command.endsWith(" pvp"))
			{
				player.sendPacket(new ExShowScreenMessage("You can not use Automacros while engaged in PvP.", ExShowScreenMessage.TOP_CENTER, 3000, 1, true, false));
				return;
			}
			player.setAutoMacroActive(_command.endsWith(" 1"));
			return;
		}
		
		// The lock button on the buff bar. Also ahead of the flood protector, so that no click is lost.
		if (_command.equals("bufflock"))
		{
			BuffLock.next(player);
			return;
		}
		
		boolean requiresBypassValidation = true;
		for (final String possibleNonHtmlCommand : _possibleNonHtmlCommands) {
			if (_command.startsWith(possibleNonHtmlCommand)) {
				requiresBypassValidation = false;
				break;
			}
		}

		if (player.isGM()) {
			player.sendDebug("Bypass", _command);
		}

		int bypassOriginId = 0;
		if (requiresBypassValidation) {
			bypassOriginId = player.validateHtmlAction(_command);
			if (bypassOriginId == -1 || bypassOriginId > 0 && !Util.isInsideRangeOfObjectId(player, bypassOriginId, Npc.INTERACTION_DISTANCE))
				// No logging here, this could be a common case where the player has the html still open and run too far away and then clicks a html action
				return;
		}

		if (!getClient().getFloodProtectors().canUseServerBypass())
			return;

		if (EventDispatcher.getInstance().hasListener(EventType.ON_PLAYER_BYPASS, player)) {
			final TerminateReturn terminateReturn = EventDispatcher.getInstance().notifyEvent(new OnPlayerBypass(player, _command), player, TerminateReturn.class);
			if (terminateReturn != null && terminateReturn.terminate())
				return;
		}

		try {
			if (_command.startsWith("admin_")) {
				AdminCommandHandler.getInstance().useAdminCommand(player, _command, true);
			}
			else if (_command.startsWith("_bbs") || CommunityBoardHandler.getInstance().isCommunityBoardCommand(_command)) {
				CommunityBoardHandler.getInstance().handleParseCommand(_command, player);
			}
			else if (_command.equals("come_here") && player.isGM()) {
				comeHere(player);
			}
			else if (_command.equals("interface_fishing_ranking")) {
				FishingChampionshipManager.getInstance().showMidResult(player);
			}
			else if (_command.startsWith("npc_")) {
				final int endOfId = _command.indexOf('_', 5);
				String id;
				if (endOfId > 0) {
					id = _command.substring(4, endOfId);
				}
				else {
					id = _command.substring(4);
				}

				if (Util.isDigit(id)) {
					final WorldObject object = World.getInstance().findObject(Integer.parseInt(id));
					if (object != null && object.isNpc() && endOfId > 0 && player.isInsideRadius2D(object, Npc.INTERACTION_DISTANCE)) {
						object.asNpc().onBypassFeedback(player, _command.substring(endOfId + 1));
					}
				}

				player.sendPacket(ActionFailed.STATIC_PACKET);
			}
			else if (_command.startsWith("item_")) {
				final int endOfId = _command.indexOf('_', 5);
				String id;
				if (endOfId > 0) {
					id = _command.substring(5, endOfId);
				}
				else {
					id = _command.substring(5);
				}
				try {
					final Item item = player.getInventory().getItemByObjectId(Integer.parseInt(id));
					if (item != null && endOfId > 0) {
						item.onBypassFeedback(player, _command.substring(endOfId + 1));
					}

					player.sendPacket(ActionFailed.STATIC_PACKET);
				} catch (final NumberFormatException nfe) {
					PacketLogger.warning("NFE for command [" + _command + "] " + nfe.getMessage());
				}
			}
			else if (_command.startsWith("_match")) {
				final String params = _command.substring(_command.indexOf('?') + 1);
				final StringTokenizer st = new StringTokenizer(params, "&");
				final int heroclass = Integer.parseInt(st.nextToken().split("=")[1]);
				final int heropage = Integer.parseInt(st.nextToken().split("=")[1]);
				final int heroid = Hero.getInstance().getHeroByClass(heroclass);
				if (heroid > 0) {
					Hero.getInstance().showHeroFights(player, heroclass, heroid, heropage);
				}
			}
			else if (_command.startsWith("_diary")) {
				final String params = _command.substring(_command.indexOf('?') + 1);
				final StringTokenizer st = new StringTokenizer(params, "&");
				final int heroclass = Integer.parseInt(st.nextToken().split("=")[1]);
				final int heropage = Integer.parseInt(st.nextToken().split("=")[1]);
				final int heroid = Hero.getInstance().getHeroByClass(heroclass);
				if (heroid > 0) {
					Hero.getInstance().showHeroDiary(player, heroclass, heroid, heropage);
				}
			}
			else if (_command.startsWith("_olympiad?command")) {
				final int arenaId = Integer.parseInt(_command.split("=")[2]);
				final IBypassHandler handler = BypassHandler.getInstance().getHandler("arenachange");
				if (handler != null) {
					handler.useBypass("arenachange " + (arenaId - 1), player, null);
				}
			}
			else if (_command.startsWith("menu_select")) {
				final Npc lastNpc = player.getLastFolkNPC();
				if (lastNpc != null && lastNpc.canInteract(player) && EventDispatcher.getInstance().hasListener(EventType.ON_NPC_MENU_SELECT, lastNpc)) {
					final String[] split = _command.substring(_command.indexOf('?') + 1).split("&");
					final int ask = Integer.parseInt(split[0].split("=")[1]);
					final int reply = Integer.parseInt(split[1].split("=")[1]);
					EventDispatcher.getInstance().notifyEventAsync(new OnNpcMenuSelect(player, lastNpc, ask, reply), lastNpc);
				}
			}
			else if (_command.startsWith("manor_menu_select")) {
				final Npc lastNpc = player.getLastFolkNPC();
				if (Config.ALLOW_MANOR && lastNpc != null && lastNpc.canInteract(player) && EventDispatcher.getInstance().hasListener(EventType.ON_NPC_MANOR_BYPASS, lastNpc)) {
					final String[] split = _command.substring(_command.indexOf('?') + 1).split("&");
					final int ask = Integer.parseInt(split[0].split("=")[1]);
					final int state = Integer.parseInt(split[1].split("=")[1]);
					final boolean time = split[2].split("=")[1].equals("1");
					EventDispatcher.getInstance().notifyEventAsync(new OnNpcManorBypass(player, lastNpc, ask, state, time), lastNpc);
				}
			}
			else if (_command.startsWith("pccafe")) {
				if (!Config.PC_CAFE_ENABLED)
					return;
				final int multisellId = Integer.parseInt(_command.substring(10).trim());
				MultisellData.getInstance().separateAndSend(multisellId, player, null, false);
			}
			else if (_command.startsWith("report")) {
				CaptchaManager.getInstance().analyseBypass(_command, player);
			}
			else {
				final IBypassHandler handler = BypassHandler.getInstance().getHandler(_command);
				if (handler != null) {
					if (bypassOriginId > 0) {
						final WorldObject bypassOrigin = World.getInstance().findObject(bypassOriginId);
						if (bypassOrigin != null && bypassOrigin.isCreature()) {
							handler.useBypass(_command, player, bypassOrigin.asCreature());
						}
						else {
							handler.useBypass(_command, player, null);
						}
					}
					else {
						handler.useBypass(_command, player, null);
					}
				}
				else {
					PacketLogger.warning(getClient() + " sent not handled RequestBypassToServer: [" + _command + "]");
				}
			}
		} catch (final Exception e) {
			PacketLogger.warning("Exception processing bypass from " + player + ": " + _command + " " + e.getMessage());
			PacketLogger.warning(CommonUtil.getStackTrace(e));
			if (player.isGM()) {
				final StringBuilder sb = new StringBuilder(200);
				sb.append("<html><body>");
				sb.append("Bypass error: " + e + "<br1>");
				sb.append("Bypass command: " + _command + "<br1>");
				sb.append("StackTrace:<br1>");
				for (final StackTraceElement ste : e.getStackTrace()) {
					sb.append(ste + "<br1>");
				}
				sb.append("</body></html>");
				// item html
				final NpcHtmlMessage msg = new NpcHtmlMessage(0, 1, sb.toString());
				msg.disableValidation();
				player.sendPacket(msg);
			}
		}
	}

	private static void comeHere(final Player player) {
		final WorldObject obj = player.getTarget();
		if (obj == null)
			return;
		if (obj.isNpc()) {
			final Npc temp = obj.asNpc();
			temp.setTarget(player);
			temp.getAI().setIntention(CtrlIntention.AI_INTENTION_MOVE_TO, player.getLocation());
		}
	}
}