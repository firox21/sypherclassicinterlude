package handlers.itemhandlers;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import org.syphercore.Config;
import org.syphercore.commons.util.Rnd;
import org.syphercore.gameserver.data.xml.ItemData;
import org.syphercore.gameserver.handler.IItemHandler;
import org.syphercore.gameserver.instancemanager.DailyResetManager;
import org.syphercore.gameserver.model.ExtractableProduct;
import org.syphercore.gameserver.model.actor.Playable;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.item.EtcItem;
import org.syphercore.gameserver.model.item.ItemTemplate;
import org.syphercore.gameserver.model.item.instance.Item;
import org.syphercore.gameserver.model.item.type.CrystalType;
import org.syphercore.gameserver.network.SystemMessageId;
import org.syphercore.gameserver.network.serverpackets.InventoryUpdate;
import org.syphercore.gameserver.network.serverpackets.SystemMessage;

/**
 * Extractable Items handler.
 * 
 * @updated THEWIZARDLIZ
 */
public class ExtractableItems implements IItemHandler {
	public @Override boolean useItem(final Playable playable, final Item item, final boolean forceUse) {
		if (!(playable instanceof final Player player)) {
			playable.sendPacket(SystemMessageId.YOUR_PET_CANNOT_CARRY_THIS_ITEM);
			return false;
		}
		if (!(item.getTemplate() instanceof final EtcItem etcitem)) {
			LOGGER.warning("ExtractableItems: Item " + item + " is not an EtcItem.");
			return false;
		}
		final List<ExtractableProduct> exitems = etcitem.getExtractableItems();
		if (!checkConds(player, item, exitems))
			return false;
		final Map<Item, Long> extractedItems = new HashMap<>();
		final List<Item> enchantedItems = new ArrayList<>();
		doExtract(player, etcitem, exitems, extractedItems, enchantedItems);
		if (extractedItems.isEmpty()) {
			player.sendPacket(SystemMessageId.THERE_WAS_NOTHING_FOUND_INSIDE);
			return true;
		}
		final InventoryUpdate playerIU = new InventoryUpdate();
		for (final Item i : enchantedItems) {
			playerIU.addModifiedItem(i);
		}
		player.sendInventoryUpdate(playerIU);
		for (final Entry<Item, Long> entry : extractedItems.entrySet()) {
			sendMessage(player, entry.getKey(), entry.getValue().longValue());
		}
		return true;
	}

	protected boolean checkConds(final Player player, final Item item, final List<ExtractableProduct> items) {
		if (items == null || items.isEmpty()) {
			LOGGER.info("No extractable data defined for " + item);
			return false;
		}
		if (!player.isInventoryUnder80(false)) {
			player.sendMessage("Not enough space in inventory. Unable to process this request until your inventory's weight is less than 80% and slot count is less than 90% of capacity.");
			return false;
		}
		if (!DailyResetManager.RESET_ITEMS.contains(item.getId()) && !player.destroyItem("Extract", item.getObjectId(), 1, player, true))
			return false;
		return true;
	}

	protected void doExtract(final Player player, final EtcItem etcitem, final List<ExtractableProduct> exitems, final Map<Item, Long> extractedItems, final List<Item> enchantedItems) {
		if (etcitem.getExtractableCountMin() > 0) {
			while (extractedItems.size() < etcitem.getExtractableCountMin()) {
				for (final ExtractableProduct expi : exitems) {
					if (etcitem.getExtractableCountMax() > 0 && extractedItems.size() == etcitem.getExtractableCountMax())
						break;
					if (Rnd.get(100000) <= expi.getChance()) {
						final long min = (long) (expi.getMin() * Config.RATE_EXTRACTABLE);
						final long max = (long) (expi.getMax() * Config.RATE_EXTRACTABLE);
						long createItemAmount = max == min ? min : Rnd.get(max - min + 1) + min;
						if (createItemAmount == 0)
							continue;
						// Do not extract the same item.
						boolean alreadyExtracted = false;
						for (final Item i : extractedItems.keySet()) {
							if (i.getTemplate().getId() == expi.getId()) {
								alreadyExtracted = true;
								break;
							}
						}
						if (alreadyExtracted && exitems.size() >= etcitem.getExtractableCountMax())
							continue;
						final ItemTemplate template = ItemData.getInstance().getTemplate(expi.getId());
						if (template == null) {
							LOGGER.warning("ExtractableItems: Could not find " + etcitem + " product template with id " + expi.getId() + "!");
							continue;
						}
						if (template.isStackable() || createItemAmount == 1) {
							final Item newItem = player.addItem("Extract", expi.getId(), createItemAmount, player, false);
							if (expi.getMaxEnchant() > 0) {
								newItem.setEnchantLevel(Rnd.get(expi.getMinEnchant(), expi.getMaxEnchant()));
								enchantedItems.add(newItem);
							}
							addItem(extractedItems, newItem, createItemAmount);
							continue;
						}
						while (createItemAmount > 0) {
							final Item newItem = player.addItem("Extract", expi.getId(), 1, player, false);
							if (expi.getMaxEnchant() > 0) {
								newItem.setEnchantLevel(Rnd.get(expi.getMinEnchant(), expi.getMaxEnchant()));
								enchantedItems.add(newItem);
							}
							addItem(extractedItems, newItem, 1);
							createItemAmount--;
						}
					}
				}
			}
			return;
		}
		for (final ExtractableProduct expi : exitems) {
			if (etcitem.getExtractableCountMax() > 0 && extractedItems.size() == etcitem.getExtractableCountMax())
				break;
			if (Rnd.get(100000) > expi.getChance())
				continue;
			final long min = (long) (expi.getMin() * Config.RATE_EXTRACTABLE);
			final long max = (long) (expi.getMax() * Config.RATE_EXTRACTABLE);
			long createItemAmount = max == min ? min : Rnd.get(max - min + 1) + min;
			if (createItemAmount == 0)
				continue;
			final ItemTemplate template = ItemData.getInstance().getTemplate(expi.getId());
			if (template == null) {
				LOGGER.warning("ExtractableItems: Could not find " + etcitem + " product template with id " + expi.getId() + "!");
				continue;
			}
			if (template.isStackable() || createItemAmount == 1) {
				final Item newItem = player.addItem("Extract", expi.getId(), createItemAmount, player, false);
				if (expi.getMaxEnchant() > 0) {
					newItem.setEnchantLevel(Rnd.get(expi.getMinEnchant(), expi.getMaxEnchant()));
					enchantedItems.add(newItem);
				}
				addItem(extractedItems, newItem, createItemAmount);
				continue;
			}
			while (createItemAmount > 0) {
				final Item newItem = player.addItem("Extract", expi.getId(), 1, player, false);
				if (expi.getMaxEnchant() > 0) {
					newItem.setEnchantLevel(Rnd.get(expi.getMinEnchant(), expi.getMaxEnchant()));
					enchantedItems.add(newItem);
				}
				addItem(extractedItems, newItem, 1);
				createItemAmount--;
			}
		}
	}

	private void addItem(final Map<Item, Long> extractedItems, final Item newItem, final long count) {
		// Max equipable item grade configuration.
		final int itemCrystalLevel = newItem.getTemplate().getCrystalType().getLevel();
		if (itemCrystalLevel > Config.MAX_EQUIPABLE_ITEM_GRADE.getLevel() && itemCrystalLevel < CrystalType.EVENT.getLevel())
			return;
		if (extractedItems.containsKey(newItem)) {
			extractedItems.put(newItem, extractedItems.get(newItem) + count);
			return;
		}
		extractedItems.put(newItem, count);
	}

	private void sendMessage(final Player player, final Item item, final long count) {
		final SystemMessage sm;
		if (count > 1) {
			sm = new SystemMessage(SystemMessageId.YOU_HAVE_OBTAINED_S2_S1);
			sm.addItemName(item);
			sm.addLong(count);
		}
		else if (item.getEnchantLevel() > 0) {
			sm = new SystemMessage(SystemMessageId.YOU_HAVE_OBTAINED_A_S1_S2);
			sm.addInt(item.getEnchantLevel());
			sm.addItemName(item);
		}
		else {
			sm = new SystemMessage(SystemMessageId.YOU_HAVE_OBTAINED_S1);
			sm.addItemName(item);
		}
		player.sendPacket(sm);
	}
}