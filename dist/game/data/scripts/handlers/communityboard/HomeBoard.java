package handlers.communityboard;

import java.text.SimpleDateFormat;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.TimeUnit;
import java.util.function.BiPredicate;
import java.util.function.Predicate;

import org.syphercore.Config;
import org.syphercore.gameserver.cache.HtmCache;
import org.syphercore.gameserver.data.sql.ClanTable;
import org.syphercore.gameserver.data.xml.BuyListData;
import org.syphercore.gameserver.data.xml.ExperienceData;
import org.syphercore.gameserver.data.xml.ItemData;
import org.syphercore.gameserver.data.xml.MultisellData;
import org.syphercore.gameserver.data.xml.SkillData;
import org.syphercore.gameserver.data.xml.VoteSiteData;
import org.syphercore.gameserver.enums.VoteSite;
import org.syphercore.gameserver.handler.CommunityBoardHandler;
import org.syphercore.gameserver.handler.IParseBoardHandler;
import org.syphercore.gameserver.instancemanager.PcCafePointsManager;
import org.syphercore.gameserver.instancemanager.PremiumManager;
import org.syphercore.gameserver.instancemanager.VoteManager;
import org.syphercore.gameserver.model.actor.Creature;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.actor.instance.Pet;
import org.syphercore.gameserver.model.item.ItemTemplate;
import org.syphercore.gameserver.model.skill.Skill;
import org.syphercore.gameserver.model.votesystem.RewardVote;
import org.syphercore.gameserver.model.votesystem.VoteSiteDef;
import org.syphercore.gameserver.model.zone.ZoneId;
import org.syphercore.gameserver.network.serverpackets.BuyList;
import org.syphercore.gameserver.network.serverpackets.ExBuySellList;
import org.syphercore.gameserver.network.serverpackets.MagicSkillUse;
import org.syphercore.gameserver.taskmanager.GameTimeTaskManager;
import org.syphercore.gameserver.instancemanager.QuestManager;
import org.syphercore.gameserver.model.quest.Event;
import org.syphercore.gameserver.model.quest.Quest;

/**
 * Home board.
 * @author Dorn (_bbsevent / _bbseventreg Auto PvP CB hooks)
 */
public class HomeBoard implements IParseBoardHandler {
	private static final String[] COMMANDS = {
		"_bbshome", "_bbstop",
	};

	private static final String[] CUSTOM_COMMANDS = {
		Config.PREMIUM_SYSTEM_ENABLED && Config.COMMUNITY_PREMIUM_SYSTEM_ENABLED ? "_bbspremium" : null,
		Config.COMMUNITYBOARD_ENABLE_MULTISELLS ? "_bbsexcmultisell" : null,
		Config.COMMUNITYBOARD_ENABLE_MULTISELLS ? "_bbsmultisell" : null,
		Config.COMMUNITYBOARD_ENABLE_MULTISELLS ? "_bbssell" : null,
		Config.COMMUNITYBOARD_ENABLE_TELEPORTS ? "_bbsteleport" : null,
		Config.COMMUNITYBOARD_ENABLE_BUFFS ? "_bbsbuff" : null,
		Config.COMMUNITYBOARD_ENABLE_HEAL ? "_bbsheal" : null,
		Config.COMMUNITYBOARD_ENABLE_DELEVEL ? "_bbsdelevel" : null,
		"_bbsvote",
		"_bbsvoteclaim",
		"_bbsvoucher",
		"_bbsevent",
		"_bbseventreg"
	};

	private static final BiPredicate<String, Player> COMBAT_CHECK = (command, player) -> {
		boolean commandCheck = false;
		for (final String c : CUSTOM_COMMANDS) {
			if (c != null && command.startsWith(c)) {
				commandCheck = true;
				break;
			}
		}
		return commandCheck && (player.isCastingNow() || player.isInCombat() || player.isInDuel() || player.isInOlympiadMode() || player.isInsideZone(ZoneId.SIEGE) || player.isInsideZone(ZoneId.PVP)
			|| player.getPvpFlag() > 0 || player.isAlikeDead() || player.isOnEvent() || player.isInStoreMode());
	};

	private static final Predicate<Player> KARMA_CHECK = player -> Config.COMMUNITYBOARD_KARMA_DISABLED && player.getReputation() < 0;

	public @Override final String[] getCommunityBoardCommands() {
		final List<String> commands = new ArrayList<>();
		commands.addAll(Arrays.asList(COMMANDS));
		commands.addAll(Arrays.asList(CUSTOM_COMMANDS));
		return commands.stream().filter(Objects::nonNull).toArray(String[]::new);
	}

	public @Override final boolean parseCommunityBoardCommand(final String command, final Player player) {
		// Old custom conditions check move to here
		if (Config.COMMUNITYBOARD_COMBAT_DISABLED && COMBAT_CHECK.test(command, player)) {
			player.sendMessage("You can't use the Community Board right now.");
			return false;
		}

		if (KARMA_CHECK.test(player)) {
			player.sendMessage("Players with Karma cannot use the Community Board.");
			return false;
		}

		if (Config.COMMUNITYBOARD_PEACE_ONLY && !player.isInsideZone(ZoneId.PEACE)) {
			player.sendMessage("Community Board cannot be used out of peace zone.");
			return false;
		}

		String returnHtml = null;
		final String customPath = Config.CUSTOM_CB_ENABLED ? "Custom/" : "";

		if ("_bbshome".equals(command) || "_bbstop".equals(command)) {
			CommunityBoardHandler.getInstance().addBypass(player, "Home", command);
			returnHtml = HtmCache.getInstance().getHtm(player, "data/html/CommunityBoard/" + customPath + "home.html");
			if (returnHtml == null) {
				returnHtml = "<html><body><br><br><center>Missing: data/html/CommunityBoard/" + customPath + "home.html</center><br><br></body></html>";
			}
			else {
				if (!Config.CUSTOM_CB_ENABLED) {
					returnHtml = returnHtml.replace("%clan_count%", Integer.toString(ClanTable.getInstance().getClanCount()));
				}
				returnHtml = applyHomeReplacements(returnHtml, player);
			}
		}
		else if ("_bbsvoucher".equals(command)) {
			returnHtml = HtmCache.getInstance().getHtm(player, "data/html/CommunityBoard/" + customPath + "voucher.html");
		}
		else if ("_bbsvote".equals(command)) {
			if (!Config.CUSTOM_VOTE_ENABLE) {
				player.sendMessage("The vote reward system is currently disabled.");
			}
			returnHtml = HtmCache.getInstance().getHtm(player, "data/html/CommunityBoard/" + customPath + "vote.html");
			returnHtml = applyVoteReplacements(returnHtml, player);
		}
		else if ("_bbsvoteclaim".equals(command)) {
			if (!Config.CUSTOM_VOTE_ENABLE) {
				player.sendMessage("The vote reward system is currently disabled.");
			}
			else {
				VoteManager.getInatance().getReward(player, VoteSite.HOPZONE.ordinal());
			}
			returnHtml = HtmCache.getInstance().getHtm(player, "data/html/CommunityBoard/" + customPath + "vote.html");
			returnHtml = applyVoteReplacements(returnHtml, player);
		}
		else if ("_bbsevent".equals(command)) {
			returnHtml = HtmCache.getInstance().getHtm(player, "data/html/CommunityBoard/" + customPath + "events/auto.html");
		}
		else if (command.startsWith("_bbseventreg;")) {
			final String remainder = command.substring("_bbseventreg;".length()).trim();
			final String[] segments = remainder.split(";");
			final String questName = segments[0];
			if (!questName.isEmpty()) {
				final Quest quest = QuestManager.getInstance().getQuest(questName);
				if (quest instanceof Event event) {
					if ((segments.length >= 2) && "leave".equalsIgnoreCase(segments[1].trim())) {
						event.tryLeaveEventRegistration(player);
					}
					else {
						event.eventBypass(player, "Participate");
					}
				}
			}
			returnHtml = HtmCache.getInstance().getHtm(player, "data/html/CommunityBoard/" + customPath + "events/auto.html");
		}
		else {
			if (command.startsWith("_bbstop;")) {
				CommunityBoardHandler.getInstance().addBypass(player, "Home", command);
				final String path = command.replace("_bbstop;", "");
				if (path.length() > 0 && path.endsWith(".html"))
					returnHtml = HtmCache.getInstance().getHtm(player, "data/html/CommunityBoard/" + customPath + path);
				if ("vote.html".equalsIgnoreCase(path)) {
					returnHtml = applyVoteReplacements(returnHtml, player);
				}
			}
			else if (command.startsWith("_bbsmultisell")) {
				final String fullBypass = command.replace("_bbsmultisell;", "");
				final String[] buypassOptions = fullBypass.split(",");
				final int multisellId = Integer.parseInt(buypassOptions[0]);
				final String page = buypassOptions[1];
				returnHtml = HtmCache.getInstance().getHtm(player, "data/html/CommunityBoard/Custom/" + page + ".html");
				MultisellData.getInstance().separateAndSend(multisellId, player, null, false);
			}
			else if (command.startsWith("_bbsexcmultisell")) {
				final String fullBypass = command.replace("_bbsexcmultisell;", "");
				final String[] buypassOptions = fullBypass.split(",");
				final int multisellId = Integer.parseInt(buypassOptions[0]);
				final String page = buypassOptions[1];
				returnHtml = HtmCache.getInstance().getHtm(player, "data/html/CommunityBoard/Custom/" + page + ".html");
				MultisellData.getInstance().separateAndSend(multisellId, player, null, true);
			}
			else if (command.startsWith("_bbssell")) {
				final String page = command.replace("_bbssell;", "");
				returnHtml = HtmCache.getInstance().getHtm(player, "data/html/CommunityBoard/Custom/" + page + ".html");
				player.sendPacket(new BuyList(BuyListData.getInstance().getBuyList(423), player, 0));
				player.sendPacket(new ExBuySellList(player, false));
			}
			else if (command.startsWith("_bbsbuff")) {
				final String fullBypass = command.replace("_bbsbuff;", "");
				final String[] buypassOptions = fullBypass.split(";");
				final int buffCount = buypassOptions.length - 1;
				final String page = buypassOptions[buffCount];
				if (player.getInventory().getInventoryItemCount(Config.COMMUNITYBOARD_CURRENCY, -1) < Config.COMMUNITYBOARD_BUFF_PRICE * buffCount) {
					player.sendMessage("Not enough currency!");
				}
				else {
					player.destroyItemByItemId("CB_Buff", Config.COMMUNITYBOARD_CURRENCY, Config.COMMUNITYBOARD_BUFF_PRICE * buffCount, player, true);
					final Pet pet = player.getPet();
					final List<Creature> targets = new ArrayList<>(4);
					targets.add(player);
					if (pet != null) {
						targets.add(pet);
					}

					player.getServitors().values().forEach(targets::add);

					for (int i = 0; i < buffCount; i++) {
						final Skill skill = SkillData.getInstance().getSkill(Integer.parseInt(buypassOptions[i].split(",")[0]), Integer.parseInt(buypassOptions[i].split(",")[1]));
						if (!Config.COMMUNITY_AVAILABLE_BUFFS.contains(skill.getId())) {
							continue;
						}
						for (final Creature target : targets) {
							if (skill.isSharedWithSummon() || target.isPlayer()) {
								skill.applyEffects(player, target);
								if (Config.COMMUNITYBOARD_CAST_ANIMATIONS) {
									player.sendPacket(new MagicSkillUse(player, target, skill.getId(), skill.getLevel(), skill.getHitTime(), skill.getReuseDelay()));
									// not recommend broadcast
									// player.broadcastPacket(new MagicSkillUse(player, target, skill.getId(), skill.getLevel(), skill.getHitTime(), skill.getReuseDelay()));
								}
							}
						}
					}
				}

				returnHtml = HtmCache.getInstance().getHtm(player, "data/html/CommunityBoard/Custom/" + page + ".html");
			}
			else if (command.equals("_bbsdelevel")) {
				if (player.getInventory().getInventoryItemCount(Config.COMMUNITYBOARD_CURRENCY, -1) < Config.COMMUNITYBOARD_DELEVEL_PRICE) {
					player.sendMessage("Not enough currency!");
				}
				else if (player.getLevel() == 1) {
					player.sendMessage("You are at minimum level!");
				}
				else {
					player.destroyItemByItemId("CB_Delevel", Config.COMMUNITYBOARD_CURRENCY, Config.COMMUNITYBOARD_DELEVEL_PRICE, player, true);
					final int newLevel = player.getLevel() - 1;
					player.setExp(ExperienceData.getInstance().getExpForLevel(newLevel));
					player.getStat().setLevel((byte) newLevel);
					player.setCurrentHpMp(player.getMaxHp(), player.getMaxMp());
					player.setCurrentCp(player.getMaxCp());
					player.broadcastUserInfo();
					player.checkPlayerSkills(); // Adjust skills according to new level.
					returnHtml = HtmCache.getInstance().getHtm(player, "data/html/CommunityBoard/Custom/delevel/complete.html");
				}
			}
			else if (command.startsWith("_bbspremium")) {
				final String fullBypass = command.replace("_bbspremium;", "");
				final String[] buypassOptions = fullBypass.split(",");
				final int premiumDays = Integer.parseInt(buypassOptions[0]);
				if (premiumDays < 1 || premiumDays > 30 || player.getInventory().getInventoryItemCount(Config.COMMUNITY_PREMIUM_COIN_ID, -1) < Config.COMMUNITY_PREMIUM_PRICE_PER_DAY * premiumDays) {
					player.sendMessage("Not enough currency!");
				}
				else {
					player.destroyItemByItemId("CB_Premium", Config.COMMUNITY_PREMIUM_COIN_ID, Config.COMMUNITY_PREMIUM_PRICE_PER_DAY * premiumDays, player, true);
					PremiumManager.getInstance().addPremiumTime(player.getAccountName(), premiumDays, TimeUnit.DAYS);
					player.sendMessage("Your account will now have premium status until " + new SimpleDateFormat("dd.MM.yyyy HH:mm").format(PremiumManager.getInstance().getPremiumExpiration(player.getAccountName()))
						+ ".");
					if (Config.PC_CAFE_RETAIL_LIKE) {
						PcCafePointsManager.getInstance().run(player);
					}
					returnHtml = HtmCache.getInstance().getHtm(player, "data/html/CommunityBoard/Custom/premium/thankyou.html");
				}
			}
		}

		if (returnHtml != null) {
			CommunityBoardHandler.separateAndSend(returnHtml, player);
		}
		return false;
	}

	private static final String applyHomeReplacements(final String html, final Player player) {
		if (html == null) {
			return null;
		}
		final SimpleDateFormat serverTimeFormat = new SimpleDateFormat("HH:mm dd.MM.yyyy");
		final String serverTime = serverTimeFormat.format(new Date());

		final GameTimeTaskManager gameTime = GameTimeTaskManager.getInstance();
		final String gameTimeText = String.format("%02d:%02d", gameTime.getGameHour(), gameTime.getGameMinute());

		String vipExpireText = "-";
		if (Config.VIP_SYSTEM_ENABLED && (player.getVipTier() > 0)) {
			final long expiration = player.getVipTierExpiration();
			if (expiration > System.currentTimeMillis()) {
				vipExpireText = serverTimeFormat.format(Date.from(Instant.ofEpochMilli(expiration)));
			}
		}

		return html.replace("%server_time%", serverTime).replace("%game_time%", gameTimeText).replace("%vip_expire%", vipExpireText);
	}

	private static final String DEFAULT_LINK = "https://l2emerge.com/";
	private static String applyVoteReplacements(final String html, final Player player) {
		if (html == null) {
			return null;
		}

		final int siteOrdinal = VoteSite.HOPZONE.ordinal();
		final VoteManager voteManager = VoteManager.getInatance();
		final boolean canClaim = voteManager.checkIndividualAvailableVote(player, siteOrdinal);

		String nextClaim = "Available now";
		if (!canClaim) {
			final String remaining = voteManager.getTimeRemainingWithSampleFormat(player, siteOrdinal);
			if (!remaining.isEmpty()) {
				nextClaim = remaining;
			}
		}

		String voteLink = DEFAULT_LINK;
		final VoteSiteDef voteSiteDef = VoteSiteData.getInstance().getSites().get(siteOrdinal);
		if (voteSiteDef != null) {
			final String url = voteSiteDef.getUrl(player);
			if (url != null && !url.isEmpty()) {
				voteLink = url;
			}
		}

		final StringBuilder rewards = new StringBuilder();
		for (final RewardVote reward : VoteSiteData.getInstance().getRewards(siteOrdinal)) {
			if (rewards.length() > 0) {
				rewards.append(", ");
			}
			final ItemTemplate template = ItemData.getInstance().getTemplate(reward.getItemId());
			rewards.append(reward.getItemCount()).append("x ").append((template != null) ? template.getName() : ("Item " + reward.getItemId()));
		}

		return html.replace("%vote_link%", voteLink).replace("%vote_reward%", rewards.toString()).replace("%vote_status%", canClaim ? "Reward ready to claim"
			: "Reward already claimed").replace("%vote_next_time%", nextClaim).replace("%vote_bonus_buffs%", "Bless of Queen, Gift of Queen, Bless of Seraphim, Gift of Seraphim, Holy Resist, Unholy Resist");
	}
}