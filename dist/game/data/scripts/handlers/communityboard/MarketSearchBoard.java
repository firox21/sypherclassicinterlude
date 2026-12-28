package handlers.communityboard;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArrayList;

import org.syphercore.commons.threads.ThreadPool;
import org.syphercore.gameserver.cache.HtmCache;
import org.syphercore.gameserver.data.sql.OfflineTraderTable;
import org.syphercore.gameserver.data.xml.ItemData;
import org.syphercore.gameserver.data.xml.RecipeData;
import org.syphercore.gameserver.enums.PrivateStoreType;
import org.syphercore.gameserver.handler.CommunityBoardHandler;
import org.syphercore.gameserver.handler.IParseBoardHandler;
import org.syphercore.gameserver.instancemanager.MapRegionManager;
import org.syphercore.gameserver.model.ManufactureItem;
import org.syphercore.gameserver.model.MapRegion;
import org.syphercore.gameserver.model.RecipeList;
import org.syphercore.gameserver.model.TradeItem;
import org.syphercore.gameserver.model.World;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.item.ItemTemplate;

/**
 * Community Board market search for private and offline stores (same town/market zone only).
 */
public class MarketSearchBoard implements IParseBoardHandler {
	private static final String[] COMMANDS = {
		"_bbsmarket"
	};

	private static final String HTML_DIR = "data/html/CommunityBoard/Custom/market/";
	private static final String PAGINATION_HTML_DIR = "data/html/CommunityBoard/Custom/boss/";
	private static final String PAGINATION_ACTION = "bypass -h _bbsmarket;page;%page%";

	private static final String QV_SEARCH = "@market_search";
	private static final String QV_PAGE = "@market_page";

	private static final String ROW_BG_A = "L2UI_Emerge.html.Bg4";
	private static final String ROW_BG_B = "L2UI_Emerge.html.Bg3";

	private static final int PER_PAGE = 10;
	private static final int MAX_INTERLUDE_ITEM_ID = 9999;
	private static final long INDEX_TTL_MS = 45_000L;

	private static final List<MarketEntry> INDEX = new CopyOnWriteArrayList<>();
	private static volatile long _indexBuiltAt;

	private static final class MarketEntry {
		final int sellerId;
		final String sellerName;
		final String itemName;
		final String icon;
		final long count;
		final long price;
		final String storeType;
		final String marketZoneKey;

		MarketEntry(final int sellerId, final String sellerName, final String itemName, final String icon, final long count, final long price, final String storeType, final String marketZoneKey) {
			this.sellerId = sellerId;
			this.sellerName = sellerName;
			this.itemName = itemName;
			this.icon = icon;
			this.count = count;
			this.price = price;
			this.storeType = storeType;
			this.marketZoneKey = marketZoneKey;
		}
	}

	public MarketSearchBoard() {
		ThreadPool.scheduleAtFixedRate(this::rebuildIndex, 15_000L, 60_000L);
	}

	@Override
	public String[] getCommunityBoardCommands() {
		return COMMANDS;
	}

	@Override
	public boolean parseCommunityBoardCommand(final String command, final Player player) {
		if (!command.startsWith(COMMANDS[0])) {
			return false;
		}
		try {
			final String[] parts = command.split(";", 4);
			if (parts.length < 2) {
				showMain(player, "");
				return true;
			}
			return switch (parts[1]) {
				case "search" -> {
					final String text = parts.length >= 3 ? parts[2].trim() : "";
					player.getQuickVariables().set(QV_SEARCH, text);
					player.getQuickVariables().set(QV_PAGE, 1);
					showResults(player);
					yield true;
				}
				case "page" -> {
					if (parts.length < 3) {
						yield false;
					}
					final int page = parseInt(parts[2], -1);
					if (page < 1) {
						yield false;
					}
					player.getQuickVariables().set(QV_PAGE, page);
					showResults(player);
					yield true;
				}
				case "track" -> {
					if (parts.length < 3) {
						yield false;
					}
					trackShop(player, parseInt(parts[2], -1));
					showResults(player);
					yield true;
				}
				default -> false;
			};
		} catch (final Exception e) {
			player.sendMessage("Market Search error.");
			return false;
		}
	}

	private void showMain(final Player player, final String searchText) {
		player.getQuickVariables().set(QV_SEARCH, searchText);
		player.getQuickVariables().set(QV_PAGE, 1);
		showResults(player);
	}

	private void showResults(final Player player) {
		ensureIndex();
		String html = HtmCache.getInstance().getHtm(player, HTML_DIR + "main.html");
		if (html == null) {
			CommunityBoardHandler.separateAndSend("<html><body><br><center>Market Search page missing.</center></body></html>", player);
			return;
		}

		final String search = getSearchText(player);
		final List<MarketEntry> matches = findMatches(player, search);
		final int totalPages = Math.max(1, (int) Math.ceil((double) matches.size() / PER_PAGE));
		final int page = Math.min(Math.max(1, player.getQuickVariables().getInt(QV_PAGE)), totalPages);
		player.getQuickVariables().set(QV_PAGE, page);

		final StringBuilder rows = new StringBuilder();
		if (matches.isEmpty()) {
			if (search.isEmpty()) {
				rows.append("<br><center><font name=hs9 color=b5a483>Enter an item name and press Search.</font></center><br>");
			}
			else {
				rows.append("<br><br><br><center><font color=FF0000 name=ScreenMessageLarge>No listings found.</font></center><br>");
			}
		}
		else {
			final String template = HtmCache.getInstance().getHtm(player, HTML_DIR + "row_template.html");
			if (template == null) {
				rows.append("<br><center><font color=FF0000>Missing row_template.html</font></center>");
			}
			else {
				final int start = (page - 1) * PER_PAGE;
				final int end = Math.min(start + PER_PAGE, matches.size());
				for (int i = start; i < end; i++) {
					rows.append(buildRow(template, matches.get(i), (i - start) % 2 == 0));
				}
			}
		}

		html = html.replace("%searchResult%", rows.toString()).replace("%pages%", buildPagination(page, totalPages)).replace("%searchtext%", search.isEmpty() ? " " : search);
		CommunityBoardHandler.separateAndSend(html, player);
	}

	private static final String buildRow(final String template, final MarketEntry entry, final boolean even) {
		final String rowBg = even ? ROW_BG_A : ROW_BG_B;
		final String track = "<button value=\"Track\" action=\"bypass -h _bbsmarket;track;" + entry.sellerId + "\" width=48 height=18 back=\"L2UI_Emerge.html.SimpleBtnBrown_Down\" fore=\"L2UI_Emerge.html.SimpleBtnBrown\">";
		return template.replace("%row_bg%", rowBg).replace("%icon%", entry.icon).replace("%itemname%", entry.itemName).replace("%seller%", entry.sellerName).replace("%price%", formatPrice(entry.price)).replace("%qty%", Long.toString(entry.count)).replace("%type%", entry.storeType).replace("%track%", track);
	}

	private void trackShop(final Player player, final int shopOwnerId) {
		if (shopOwnerId < 1) {
			player.sendMessage("Invalid seller.");
			return;
		}
		final Player shopOwner = World.getInstance().getPlayer(shopOwnerId);
		final String storeType = findStoreTypeForOwner(shopOwnerId);
		showMarketTrackArrow(player, shopOwner, storeType);
	}

	/**
	 * Points the client compass/radar at a private or offline store character (no world map).
	 * @param player the searching player
	 * @param shopOwner the store owner, if still in the world
	 * @param storeType listing type from the market index (Sell, Buy, Package, Craft)
	 */
	private static void showMarketTrackArrow(final Player player, final Player shopOwner, final String storeType) {
		if (player == null) {
			return;
		}
		if (shopOwner == null) {
			player.sendMessage("This shop is no longer available.");
			return;
		}
		if (!isShopAvailable(shopOwner)) {
			player.sendMessage("This shop is no longer available.");
			return;
		}
		if (!isSameMarketZone(player, shopOwner)) {
			player.sendMessage("This shop is no longer available.");
			return;
		}
		player.getRadar().addMarker(shopOwner.getX(), shopOwner.getY(), shopOwner.getZ());
		if ("Buy".equalsIgnoreCase(storeType)) {
			player.sendMessage("Tracking buyer: " + shopOwner.getName());
		}
		else {
			player.sendMessage("Tracking seller: " + shopOwner.getName());
		}
	}

	private static boolean isShopAvailable(final Player shopOwner) {
		if (shopOwner == null) {
			return false;
		}
		if (!shopOwner.isInStoreMode()) {
			return false;
		}
		final PrivateStoreType type = shopOwner.getPrivateStoreType();
		return (type != null) && (type != PrivateStoreType.NONE) && (type != PrivateStoreType.SELL_MANAGE) && (type != PrivateStoreType.BUY_MANAGE) && (type != PrivateStoreType.SELL_BUFFS);
	}

	private static boolean isSameMarketZone(final Player player, final Player shopOwner) {
		final String playerZone = getMarketZoneKey(player);
		final String shopZone = getMarketZoneKey(shopOwner);
		return !playerZone.isEmpty() && playerZone.equals(shopZone);
	}

	/**
	 * Town/market zone key used to scope listings (e.g. Giran Castle Town and Giran Habor both map to "giran").
	 * @param player the player whose current map region is resolved
	 * @return normalized market zone key, or empty string when unavailable
	 */
	private static String getMarketZoneKey(final Player player) {
		if (player == null) {
			return "";
		}
		final MapRegion region = MapRegionManager.getInstance().getMapRegion(player);
		if (region == null) {
			return "";
		}
		final String town = region.getTown();
		if ((town == null) || town.isEmpty()) {
			return region.getName().toLowerCase(Locale.ENGLISH);
		}
		final int space = town.indexOf(' ');
		if (space > 0) {
			return town.substring(0, space).toLowerCase(Locale.ENGLISH);
		}
		return town.toLowerCase(Locale.ENGLISH);
	}

	private String findStoreTypeForOwner(final int shopOwnerId) {
		for (final MarketEntry entry : INDEX) {
			if (entry.sellerId == shopOwnerId) {
				return entry.storeType;
			}
		}
		return "Sell";
	}

	private List<MarketEntry> findMatches(final Player player, final String search) {
		if (search.isEmpty()) {
			return List.of();
		}
		final String viewerZone = getMarketZoneKey(player);
		if (viewerZone.isEmpty()) {
			return List.of();
		}
		final String needle = search.toLowerCase(Locale.ENGLISH);
		final List<MarketEntry> result = new ArrayList<>();
		for (final MarketEntry entry : INDEX) {
			if (!viewerZone.equals(entry.marketZoneKey)) {
				continue;
			}
			if (entry.itemName.toLowerCase(Locale.ENGLISH).contains(needle)) {
				result.add(entry);
			}
		}
		result.sort((a, b) -> {
			final int nameCmp = a.itemName.compareToIgnoreCase(b.itemName);
			if (nameCmp != 0) {
				return nameCmp;
			}
			return Long.compare(a.price, b.price);
		});
		return result;
	}

	private void ensureIndex() {
		if ((System.currentTimeMillis() - _indexBuiltAt) > INDEX_TTL_MS) {
			rebuildIndex();
		}
	}

	private void rebuildIndex() {
		final List<MarketEntry> list = new ArrayList<>();
		final Set<Integer> processed = new HashSet<>();

		for (final int charId : OfflineTraderTable.getInstance().getActiveTraderIds()) {
			final Player trader = World.getInstance().getPlayer(charId);
			if ((trader != null) && trader.isInStoreMode()) {
				processed.add(charId);
				collectTrader(list, trader);
			}
		}

		for (final Player trader : World.getInstance().getPlayers()) {
			if ((trader == null) || !trader.isInStoreMode() || processed.contains(trader.getObjectId())) {
				continue;
			}
			final PrivateStoreType type = trader.getPrivateStoreType();
			if ((type == PrivateStoreType.NONE) || (type == PrivateStoreType.SELL_MANAGE) || (type == PrivateStoreType.BUY_MANAGE) || (type == PrivateStoreType.SELL_BUFFS)) {
				continue;
			}
			collectTrader(list, trader);
		}

		INDEX.clear();
		INDEX.addAll(list);
		_indexBuiltAt = System.currentTimeMillis();
	}

	private static void collectTrader(final List<MarketEntry> list, final Player trader) {
		final String marketZoneKey = getMarketZoneKey(trader);
		if (marketZoneKey.isEmpty()) {
			return;
		}
		final int sellerId = trader.getObjectId();
		final String sellerName = trader.getName();

		switch (trader.getPrivateStoreType()) {
			case SELL -> {
				for (final TradeItem item : trader.getSellList().getItems()) {
					addTradeItem(list, sellerId, sellerName, item, "Sell", marketZoneKey);
				}
			}
			case PACKAGE_SELL -> {
				for (final TradeItem item : trader.getSellList().getItems()) {
					addTradeItem(list, sellerId, sellerName, item, "Package", marketZoneKey);
				}
			}
			case BUY -> {
				for (final TradeItem item : trader.getBuyList().getItems()) {
					addTradeItem(list, sellerId, sellerName, item, "Buy", marketZoneKey);
				}
			}
			case MANUFACTURE -> {
				for (final ManufactureItem craft : trader.getManufactureItems().values()) {
					final RecipeList recipe = RecipeData.getInstance().getRecipeList(craft.getRecipeId());
					if (recipe == null) {
						continue;
					}
					final ItemTemplate tpl = ItemData.getInstance().getTemplate(recipe.getItemId());
					if (tpl == null) {
						continue;
					}
					final String icon = tpl.getIcon() != null ? tpl.getIcon() : "icon.etc_question_mark_i00";
					list.add(new MarketEntry(sellerId, sellerName, tpl.getName(), icon, 1, craft.getCost(), "Craft", marketZoneKey));
				}
			}
			default -> {
			}
		}
	}

	private static void addTradeItem(final List<MarketEntry> list, final int sellerId, final String sellerName, final TradeItem item, final String storeType, final String marketZoneKey) {
		if (item == null) {
			return;
		}
		final ItemTemplate tpl = item.getItem();
		if ((tpl == null) || (tpl.getId() > MAX_INTERLUDE_ITEM_ID)) {
			return;
		}
		final long count = item.getCount() > 0 ? item.getCount() : item.getStoreCount();
		if (count <= 0) {
			return;
		}
		final String icon = tpl.getIcon() != null ? tpl.getIcon() : "icon.etc_question_mark_i00";
		list.add(new MarketEntry(sellerId, sellerName, tpl.getName(), icon, count, item.getPrice(), storeType, marketZoneKey));
	}

	private static final String formatPrice(final long price) {
		return Long.toString(price);
	}

	private static final String getSearchText(final Player player) {
		final String s = player.getQuickVariables().getString(QV_SEARCH);
		return s != null ? s.trim() : "";
	}

	private static final int parseInt(final String s, final int fallback) {
		try {
			return Integer.parseInt(s.trim());
		} catch (final NumberFormatException e) {
			return fallback;
		}
	}

	private static final String buildPagination(final int page, final int totalPages) {
		if (totalPages <= 1) {
			return "";
		}
		String btnCurrent = HtmCache.getInstance().getHtm(null, PAGINATION_HTML_DIR + "pagination_button_current.html");
		String btnPage = HtmCache.getInstance().getHtm(null, PAGINATION_HTML_DIR + "pagination_button_page.html");
		String btnPrev = HtmCache.getInstance().getHtm(null, PAGINATION_HTML_DIR + "pagination_button_prev.html");
		String btnNext = HtmCache.getInstance().getHtm(null, PAGINATION_HTML_DIR + "pagination_button_next.html");
		if (btnCurrent == null || btnPage == null || btnPrev == null || btnNext == null) {
			return "";
		}
		btnPage = btnPage.replace("bypass -h _bbsboss page %page%", PAGINATION_ACTION);
		btnPrev = btnPrev.replace("bypass -h _bbsboss page %page%", PAGINATION_ACTION);
		btnNext = btnNext.replace("bypass -h _bbsboss page %page%", PAGINATION_ACTION);
		final StringBuilder sb = new StringBuilder();
		sb.append("<table width=736 cellpadding=0 cellspacing=0><tr><td align=center><table width=").append(Math.min(totalPages, 10) * 28).append("><tr>");
		if (page > 1) {
			sb.append(btnPrev.replace("%page%", String.valueOf(page - 1)));
		}
		final int startPage = Math.max(1, page - 4);
		final int endPage = Math.min(totalPages, startPage + 9);
		for (int i = startPage; i <= endPage; i++) {
			if (i == page) {
				sb.append(btnCurrent.replace("%page%", String.valueOf(i)));
			}
			else {
				sb.append(btnPage.replace("%page%", String.valueOf(i)));
			}
		}
		if (page < totalPages) {
			sb.append(btnNext.replace("%page%", String.valueOf(page + 1)));
		}
		sb.append("</tr></table></td></tr></table>");
		return sb.toString();
	}
}
