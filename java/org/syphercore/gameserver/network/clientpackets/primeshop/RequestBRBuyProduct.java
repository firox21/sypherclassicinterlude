package org.syphercore.gameserver.network.clientpackets.primeshop;

import java.util.Calendar;
import java.util.LinkedList;
import java.util.List;

import org.syphercore.Config;
import org.syphercore.commons.threads.ThreadPool;
import org.syphercore.gameserver.data.xml.PrimeShopData;
import org.syphercore.gameserver.enums.ExBrProductReplyType;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.actor.request.PrimeShopRequest;
import org.syphercore.gameserver.model.holders.ItemHolder;
import org.syphercore.gameserver.model.itemcontainer.Inventory;
import org.syphercore.gameserver.model.primeshop.PrimeShopBinder;
import org.syphercore.gameserver.model.primeshop.PrimeShopGroup;
import org.syphercore.gameserver.model.primeshop.PrimeShopItem;
import org.syphercore.gameserver.model.primeshop.PrimeShopService;
import org.syphercore.gameserver.model.variables.AccountVariables;
import org.syphercore.gameserver.network.clientpackets.ClientPacket;
import org.syphercore.gameserver.network.serverpackets.primeshop.ExBRBuyProduct;
import org.syphercore.gameserver.network.serverpackets.primeshop.ExBRGamePoint;
import org.syphercore.gameserver.util.Util;

public class RequestBRBuyProduct extends ClientPacket
{
	private static final int HERO_COINS = 23805;
	private static final int MAX_COUNT = 100; // The most the client shop window lets a player enter.
	
	private int _brId;
	private int _count;
	
	@Override
	protected void readImpl()
	{
		_brId = readInt();
		_count = readInt();
	}
	
	@Override
	protected void runImpl()
	{
		final Player player = getPlayer();
		if (player == null)
		{
			return;
		}
		
		if (player.hasItemRequest() || player.hasRequest(PrimeShopRequest.class))
		{
			player.sendPacket(new ExBRBuyProduct(ExBrProductReplyType.INVALID_USER_STATE));
			return;
		}
		
		player.addRequest(new PrimeShopRequest(player));
		
		final PrimeShopGroup item = PrimeShopData.getInstance().getItem(_brId);
		if (validatePlayer(item, _count, player))
		{
			
			boolean hasItems = true;
			// First loop to validate all items.
			for (ItemHolder itemHolder : validatePaymentId(item))
			{
				final int paymentId = itemHolder.getId();
				final long price = itemHolder.getCount() * _count;
				if (price < 1)
				{
					hasItems = false;
				}
				else if (paymentId < 0)
				{
					hasItems = false;
				}
				else if (paymentId > 0)
				{
					if (player.getInventory().getInventoryItemCount(paymentId, 0) < price)
					{
						hasItems = false;
					}
				}
				else // This is always 0.
				{
					if (player.getPrimePoints() < price)
					{
						hasItems = false;
					}
				}
			}
			
			if (!hasItems)
			{
				player.sendPacket(new ExBRBuyProduct(ExBrProductReplyType.LACK_OF_POINT));
				player.removeRequest(PrimeShopRequest.class);
				return;
			}
			
			// Second loop, only if all criteria has been met!
			// This should always be reached if player has all the coins needed for the purchase.
			for (ItemHolder itemHolder : validatePaymentId(item))
			{
				final int paymentId = itemHolder.getId();
				final long price = itemHolder.getCount() * _count;
				if (paymentId > 0)
				{
					player.destroyItemByItemId("PrimeShop-" + item.getBrId(), paymentId, price, player, true);
				}
				else if (paymentId == 0)
				{
					if (!player.tryDeductPrimePoints((int) price))
					{
						player.sendPacket(new ExBRBuyProduct(ExBrProductReplyType.LACK_OF_POINT));
						player.removeRequest(PrimeShopRequest.class);
						return;
					}
					if (Config.VIP_SYSTEM_PRIME_AFFECT)
					{
						player.updateVipPoints(price);
					}
				}
			}
			
			for (PrimeShopItem subItem : item.getItems())
			{
				PrimeShopBinder.deliver(subItem, _count, (itemId, count) -> player.addItem("PrimeShop", itemId, count, player, true));
			}
			if (item.isVipGift())
			{
				player.getAccountVariables().set(AccountVariables.VIP_ITEM_BOUGHT, System.currentTimeMillis());
			}
			
			// Update account variables.
			if (item.getAccountDailyLimit() > 0)
			{
				final String dailyCountKey = AccountVariables.PRIME_SHOP_PRODUCT_DAILY_COUNT + item.getBrId();
				player.getAccountVariables().set(dailyCountKey, player.getAccountVariables().getInt(dailyCountKey, 0) + _count);
			}
			if (item.getAccountBuyLimit() > 0)
			{
				final String buyCountKey = AccountVariables.PRIME_SHOP_PRODUCT_COUNT + item.getBrId();
				player.getAccountVariables().set(buyCountKey, player.getAccountVariables().getInt(buyCountKey, 0) + _count);
			}
			
			player.sendPacket(new ExBRBuyProduct(ExBrProductReplyType.SUCCESS));
			player.sendPacket(new ExBRGamePoint(player));
		}
		
		ThreadPool.schedule(() -> player.removeRequest(PrimeShopRequest.class), 1000);
	}
	
	/**
	 * @param item
	 * @param count
	 * @param player
	 * @return
	 */
	private static boolean validatePlayer(PrimeShopGroup item, int count, Player player)
	{
		final long currentTime = System.currentTimeMillis() / 1000;
		if (item == null)
		{
			// Not punished: the shop may have been reloaded while the player had the window open.
			player.sendPacket(new ExBRBuyProduct(ExBrProductReplyType.INVALID_PRODUCT));
			return false;
		}
		else if ((count < 1) || (count > MAX_COUNT))
		{
			Util.handleIllegalPlayerAction(player, player + " tried to buy invalid itemcount [" + count + "] from Prime", Config.DEFAULT_PUNISH);
			player.sendPacket(new ExBRBuyProduct(ExBrProductReplyType.INVALID_USER_STATE));
			return false;
		}
		else if ((item.getMinLevel() > 0) && (item.getMinLevel() > player.getLevel()))
		{
			player.sendPacket(new ExBRBuyProduct(ExBrProductReplyType.INVALID_USER));
			return false;
		}
		else if ((item.getMaxLevel() > 0) && (item.getMaxLevel() < player.getLevel()))
		{
			player.sendPacket(new ExBRBuyProduct(ExBrProductReplyType.INVALID_USER));
			return false;
		}
		else if ((item.getMinBirthday() > 0) && (item.getMinBirthday() > player.getBirthdays()))
		{
			player.sendPacket(new ExBRBuyProduct(ExBrProductReplyType.INVALID_USER_STATE));
			return false;
		}
		else if ((item.getMaxBirthday() > 0) && (item.getMaxBirthday() < player.getBirthdays()))
		{
			player.sendPacket(new ExBRBuyProduct(ExBrProductReplyType.INVALID_USER_STATE));
			return false;
		}
		else if ((Calendar.getInstance().get(Calendar.DAY_OF_WEEK) & item.getDaysOfWeek()) == 0)
		{
			player.sendPacket(new ExBRBuyProduct(ExBrProductReplyType.NOT_DAY_OF_WEEK));
			return false;
		}
		else if ((item.getStartSale() > 1) && (item.getStartSale() > currentTime))
		{
			player.sendPacket(new ExBRBuyProduct(ExBrProductReplyType.BEFORE_SALE_DATE));
			return false;
		}
		else if ((item.getEndSale() > 1) && (item.getEndSale() < currentTime))
		{
			player.sendPacket(new ExBRBuyProduct(ExBrProductReplyType.AFTER_SALE_DATE));
			return false;
		}
		else if ((item.getAccountDailyLimit() > 0) && ((count + player.getAccountVariables().getInt(AccountVariables.PRIME_SHOP_PRODUCT_DAILY_COUNT + item.getBrId(), 0)) > item.getAccountDailyLimit()))
		{
			player.sendPacket(new ExBRBuyProduct(ExBrProductReplyType.SOLD_OUT));
			return false;
		}
		else if ((item.getAccountBuyLimit() > 0) && ((count + player.getAccountVariables().getInt(AccountVariables.PRIME_SHOP_PRODUCT_COUNT + item.getBrId(), 0)) > item.getAccountBuyLimit()))
		{
			player.sendPacket(new ExBRBuyProduct(ExBrProductReplyType.SOLD_OUT));
			return false;
		}
		
		if ((item.getVipTier() > player.getVipTier()) || (item.isVipGift() && !canReceiveGift(player, item)))
		{
			player.sendPacket(new ExBRBuyProduct(ExBrProductReplyType.SOLD_OUT));
			return false;
		}
		
		final String refusal = PrimeShopService.getRefusal(player, item, count);
		if (refusal != null)
		{
			player.sendMessage(refusal);
			player.sendPacket(new ExBRBuyProduct(ExBrProductReplyType.INVALID_USER_STATE));
			return false;
		}
		
		final int weight = item.getWeight() * count;
		final long slots = item.getCount() * count;
		if (player.getInventory().validateWeight(weight))
		{
			if (item.getCount() == 1)
			{
				if (!player.getInventory().validateCapacity(slots))
				{
					player.sendPacket(new ExBRBuyProduct(ExBrProductReplyType.INVENTORY_OVERFLOW));
					return false;
				}
			}
			else if (!player.getInventory().validateCapacity(count))
			{
				player.sendPacket(new ExBRBuyProduct(ExBrProductReplyType.INVENTORY_OVERFLOW));
				return false;
			}
		}
		else
		{
			player.sendPacket(new ExBRBuyProduct(ExBrProductReplyType.INVENTORY_OVERFLOW));
			return false;
		}
		
		return true;
	}
	
	/**
	 * Check if player can receive Gift from L2 Store
	 * @param player player in question
	 * @param item requested item.
	 * @return true if player can receive gift item.
	 */
	private static boolean canReceiveGift(Player player, PrimeShopGroup item)
	{
		if (!Config.VIP_SYSTEM_ENABLED)
		{
			return false;
		}
		if (player.getVipTier() <= 0)
		{
			return false;
		}
		else if (item.getVipTier() != player.getVipTier())
		{
			player.sendMessage("This item is not for your vip tier!");
			return false;
		}
		else
		{
			return player.getAccountVariables().getLong(AccountVariables.VIP_ITEM_BOUGHT, 0) <= 0;
		}
	}
	
	private static List<ItemHolder> validatePaymentId(PrimeShopGroup item)
	{
		
		List<ItemHolder> temp = new LinkedList<>();
		switch (item.getPaymentType())
		{
			case 0: // Emerge Coin
			{
				if (item.getVipTier() > 0)
				{
					if (item.getPrice() > 0)
					{
						temp.add(new ItemHolder(Inventory.GOLD_COIN, item.getPrice()));
					}
					if (item.getSilverCoin() > 0)
					{
						temp.add(new ItemHolder(Inventory.SILVER_COIN, item.getSilverCoin()));
					}
				}
				else
				{
					temp.add(new ItemHolder(0, item.getPrice()));
				}
				return temp;
			}
			case 1: // Adenas
			{
				temp.add(new ItemHolder(Inventory.ADENA_ID, item.getPrice())); // Is this even used????
				return temp;
			}
			case 2: // Hero coins
			{
				temp.add(new ItemHolder(HERO_COINS, item.getPrice())); // Is this even used????
				return temp;
			}
		}
		temp.add(new ItemHolder(-1, -1));
		return temp;
	}
}
