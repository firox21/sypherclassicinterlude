package org.syphercore.gameserver.model.primeshop;

import java.util.logging.Logger;

import org.syphercore.gameserver.data.xml.ItemData;
import org.syphercore.gameserver.model.item.ItemTemplate;
import org.syphercore.gameserver.model.item.instance.Item;
import org.syphercore.gameserver.model.variables.ItemVariables;

/**
 * Hands out what was bought in the shop, so that it cannot be traded, dropped or sold.<br>
 * Equipment is locked copy by copy, because players also get the same items elsewhere.<br>
 * Stackable items would merge with other copies, so their template has to be locked instead.
 */
public class PrimeShopBinder
{
	private static final Logger LOGGER = Logger.getLogger(PrimeShopBinder.class.getName());
	
	@FunctionalInterface
	public interface ItemReceiver
	{
		Item add(int itemId, long count);
	}
	
	private PrimeShopBinder()
	{
	}
	
	/**
	 * @param shopItem the item of the product
	 * @param productCount how many products were bought
	 * @param receiver puts the items where they belong and returns the created item
	 */
	public static void deliver(PrimeShopItem shopItem, int productCount, ItemReceiver receiver)
	{
		final int itemId = shopItem.getId();
		final long count = shopItem.getCount() * productCount;
		final ItemTemplate template = ItemData.getInstance().getTemplate(itemId);
		if ((template == null) || template.isStackable() || !template.isEquipable())
		{
			if ((template != null) && (template.isTradeable() || template.isDropable() || template.isSellable()))
			{
				LOGGER.warning("Sypher Shop item " + itemId + " can be traded, dropped or sold. Give it an id of its own that is locked.");
			}
			receiver.add(itemId, count);
			return;
		}
		
		// One at a time, a bigger count returns only the last item.
		for (long i = 0; i < count; i++)
		{
			final Item item = receiver.add(itemId, 1);
			if (item != null)
			{
				item.getVariables().set(ItemVariables.SHOP_BOUND, true);
				item.getVariables().storeMe();
			}
		}
	}
}
