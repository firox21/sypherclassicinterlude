package handlers.bypasshandlers;

import java.util.List;
import java.util.StringTokenizer;
import java.util.concurrent.TimeUnit;

import org.syphercore.Config;
import org.syphercore.commons.util.CommonUtil;
import org.syphercore.gameserver.enums.AttributeType;
import org.syphercore.gameserver.handler.IBypassHandler;
import org.syphercore.gameserver.model.Spawn;
import org.syphercore.gameserver.model.World;
import org.syphercore.gameserver.model.WorldObject;
import org.syphercore.gameserver.model.actor.Creature;
import org.syphercore.gameserver.model.actor.Npc;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.holders.DropGroupHolder;
import org.syphercore.gameserver.model.holders.DropHolder;
import org.syphercore.gameserver.network.serverpackets.NpcHtmlMessage;
import org.syphercore.gameserver.util.HtmlUtil;

public class NpcViewMod implements IBypassHandler {
	private static final String[] COMMANDS = {
		"NpcViewMod"
	};

	public @Override final boolean useBypass(final String command, final Player player, final Creature bypassOrigin) {
		final StringTokenizer st = new StringTokenizer(command);
		st.nextToken();
		if (!st.hasMoreTokens()) {
			LOGGER.warning("Bypass[NpcViewMod] used without enough parameters.");
			return false;
		}
		final String actualCommand = st.nextToken();
		return switch (actualCommand.toLowerCase()) {
			case "view" -> {
				final WorldObject target;
				if (st.hasMoreElements()) {
					try {
						target = World.getInstance().findObject(Integer.parseInt(st.nextToken()));
					} catch (final NumberFormatException e) {
						yield false;
					}
				}
				else {
					target = player.getTarget();
				}
				final Npc npc = target instanceof Npc ? target.asNpc() : null;
				if (npc == null)
					yield false;
				sendNpcView(player, npc);
				yield true;
			}
			case "skills" -> {
				final WorldObject target;
				if (st.hasMoreElements()) {
					try {
						target = World.getInstance().findObject(Integer.parseInt(st.nextToken()));
					} catch (final NumberFormatException e) {
						yield false;
					}
				}
				else {
					target = player.getTarget();
				}
				final Npc npc = target instanceof Npc ? target.asNpc() : null;
				if (npc == null)
					yield false;
				sendNpcSkillView(player, npc);
				yield true;
			}
			case "aggrolist" -> {
				final WorldObject target;
				if (st.hasMoreElements()) {
					try {
						target = World.getInstance().findObject(Integer.parseInt(st.nextToken()));
					} catch (final NumberFormatException e) {
						yield false;
					}
				}
				else {
					target = player.getTarget();
				}
				final Npc npc = target instanceof Npc ? target.asNpc() : null;
				if (npc == null)
					yield false;
				sendAggroListView(player, npc);
				yield true;
			}
			default -> true;
		};
	}

	public @Override final String[] getBypassList() {
		return COMMANDS;
	}

	public static void sendNpcView(final Player player, final Npc npc) {
		final NpcHtmlMessage html = new NpcHtmlMessage();
		html.setFile(player, "data/html/mods/NpcView/Info.htm");
		html.replace("%name%", npc.getName());
		html.replace("%hpGauge%", HtmlUtil.getHpGauge(250, (long) npc.getCurrentHp(), npc.getMaxHp(), false));
		html.replace("%mpGauge%", HtmlUtil.getMpGauge(250, (long) npc.getCurrentMp(), npc.getMaxMp(), false));

		final Spawn npcSpawn = npc.getSpawn();
		if (npcSpawn == null || npcSpawn.getRespawnMinDelay() == 0) {
			html.replace("%respawn%", "None");
		}
		else {
			long minRespawnDelay = (long) (npcSpawn.getRespawnMinDelay() * Config.RAID_MIN_RESPAWN_MULTIPLIER);
			long maxRespawnDelay = (long) (npcSpawn.getRespawnMaxDelay() * Config.RAID_MAX_RESPAWN_MULTIPLIER);
			TimeUnit timeUnit = TimeUnit.MILLISECONDS;

			long min = Long.MAX_VALUE;
			for (final TimeUnit tu : TimeUnit.values()) {
				final long minTimeFromMillis = tu.convert(npcSpawn.getRespawnMinDelay(), TimeUnit.MILLISECONDS);
				final long maxTimeFromMillis = tu.convert(npcSpawn.getRespawnMaxDelay(), TimeUnit.MILLISECONDS);
				if (TimeUnit.MILLISECONDS.convert(minTimeFromMillis, tu) == npcSpawn.getRespawnMinDelay() && TimeUnit.MILLISECONDS.convert(maxTimeFromMillis, tu) == npcSpawn.getRespawnMaxDelay()
					&& min > minTimeFromMillis) {
					min = minTimeFromMillis;
					timeUnit = tu;
				}
			}
			minRespawnDelay = timeUnit.convert(minRespawnDelay, TimeUnit.MILLISECONDS);
			maxRespawnDelay = timeUnit.convert(maxRespawnDelay, TimeUnit.MILLISECONDS);
			final String timeUnitName = timeUnit.name().charAt(0) + timeUnit.name().toLowerCase().substring(1);
			if (npcSpawn.hasRespawnRandom()) {
				html.replace("%respawn%", minRespawnDelay + "-" + maxRespawnDelay + " " + timeUnitName);
			}
			else {
				html.replace("%respawn%", minRespawnDelay + " " + timeUnitName);
			}
		}

		html.replace("%atktype%", CommonUtil.capitalizeFirst(npc.getAttackType().name().toLowerCase()));
		html.replace("%atkrange%", npc.getStat().getPhysicalAttackRange());
		html.replace("%patk%", npc.getPAtk());
		html.replace("%pdef%", npc.getPDef());
		html.replace("%matk%", npc.getMAtk());
		html.replace("%mdef%", npc.getMDef());
		html.replace("%atkspd%", npc.getPAtkSpd());
		html.replace("%castspd%", npc.getMAtkSpd());
		html.replace("%critrate%", npc.getStat().getCriticalHit());
		html.replace("%evasion%", npc.getEvasionRate());
		html.replace("%accuracy%", npc.getStat().getAccuracy());
		html.replace("%speed%", (int) npc.getStat().getMoveSpeed());
		html.replace("%attributeatktype%", npc.getStat().getAttackElement().name());
		html.replace("%attributeatkvalue%", npc.getStat().getAttackElementValue(npc.getStat().getAttackElement()));
		html.replace("%attributefire%", npc.getStat().getDefenseElementValue(AttributeType.FIRE));
		html.replace("%attributewater%", npc.getStat().getDefenseElementValue(AttributeType.WATER));
		html.replace("%attributewind%", npc.getStat().getDefenseElementValue(AttributeType.WIND));
		html.replace("%attributeearth%", npc.getStat().getDefenseElementValue(AttributeType.EARTH));
		html.replace("%attributedark%", npc.getStat().getDefenseElementValue(AttributeType.DARK));
		html.replace("%attributeholy%", npc.getStat().getDefenseElementValue(AttributeType.HOLY));
		html.replace("%dropListButtons%", getDropListButtons(npc));
		player.sendPacket(html);
	}

	private void sendNpcSkillView(final Player player, final Npc npc) {
		final NpcHtmlMessage html = new NpcHtmlMessage();
		html.setFile(player, "data/html/mods/NpcView/Skills.htm");

		final StringBuilder sb = new StringBuilder();
		npc.getSkills().values().forEach(s -> {
			sb.append("<table width=277 height=32 cellspacing=0 background=\"L2UI_CT1.Windows.Windows_DF_TooltipBG\">");
			sb.append("<tr><td width=32>");
			sb.append("<img src=\"");
			sb.append(s.getIcon());
			sb.append("\" width=32 height=32>");
			sb.append("</td><td width=110>");
			sb.append(s.getName());
			sb.append("</td>");
			sb.append("<td width=45 align=center>");
			sb.append(s.getId());
			sb.append("</td>");
			sb.append("<td width=35 align=center>");
			sb.append(s.getLevel());
			sb.append("</td></tr></table>");
		});

		html.replace("%skills%", sb.toString());
		html.replace("%npc_name%", npc.getName());
		html.replace("%npcId%", npc.getId());
		player.sendPacket(html);
	}

	private void sendAggroListView(final Player player, final Npc npc) {
		final NpcHtmlMessage html = new NpcHtmlMessage();
		html.setFile(player, "data/html/mods/NpcView/AggroList.htm");

		final StringBuilder sb = new StringBuilder();
		if (npc.isAttackable()) {
			npc.asAttackable().getAggroList().values().forEach(a -> {
				sb.append("<table width=277 height=32 cellspacing=0 background=\"L2UI_CT1.Windows.Windows_DF_TooltipBG\">");
				sb.append("<tr><td width=110>");
				sb.append(a.getAttacker() != null ? a.getAttacker().getName() : "NULL");
				sb.append("</td>");
				sb.append("<td width=60 align=center>");
				sb.append(a.getHate());
				sb.append("</td>");
				sb.append("<td width=60 align=center>");
				sb.append(a.getDamage());
				sb.append("</td></tr></table>");
			});
		}

		html.replace("%aggrolist%", sb.toString());
		html.replace("%npc_name%", npc.getName());
		html.replace("%npcId%", npc.getId());
		html.replace("%objid%", npc.getObjectId());
		player.sendPacket(html);
	}

	private static final String getDropListButtons(final Npc npc) {
		final StringBuilder sb = new StringBuilder();
		final List<DropGroupHolder> dropListGroups = npc.getTemplate().getDropGroups();
		final List<DropHolder> dropListDeath = npc.getTemplate().getDropList();
		final List<DropHolder> dropListSpoil = npc.getTemplate().getSpoilList();
		if (dropListGroups != null || dropListDeath != null || dropListSpoil != null) {
			sb.append("<table width=275 cellpadding=0 cellspacing=0><tr>");
			if (dropListGroups != null || dropListDeath != null) {
				sb.append("<td align=center><button value=\"Show Drop\" width=100 height=25 action=\"bypass _bbssearchtool;showdroplist;" + npc.getId()
					+ "\" back=\"L2UI_CT1.Button_DF_Calculator_Down\" fore=\"L2UI_CT1.Button_DF_Calculator\"></td>");
			}
			if (dropListSpoil != null) {
				sb.append("<td align=center><button value=\"Show Spoil\" width=100 height=25 action=\"bypass _bbssearchtool;showspoillist;" + npc.getId()
					+ "\" back=\"L2UI_CT1.Button_DF_Calculator_Down\" fore=\"L2UI_CT1.Button_DF_Calculator\"></td>");
			}
			sb.append("</tr></table>");
		}
		return sb.toString();
	}
}