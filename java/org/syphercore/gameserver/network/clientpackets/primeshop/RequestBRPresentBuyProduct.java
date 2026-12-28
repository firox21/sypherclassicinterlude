package org.syphercore.gameserver.network.clientpackets.primeshop;

import java.util.Calendar;

import org.syphercore.Config;
import org.syphercore.commons.threads.ThreadPool;
import org.syphercore.gameserver.data.sql.CharInfoTable;
import org.syphercore.gameserver.data.xml.PrimeShopData;
import org.syphercore.gameserver.enums.ExBrProductReplyType;
import org.syphercore.gameserver.enums.MailType;
import org.syphercore.gameserver.instancemanager.MailManager;
import org.syphercore.gameserver.model.Message;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.actor.request.PrimeShopRequest;
import org.syphercore.gameserver.model.itemcontainer.Inventory;
import org.syphercore.gameserver.model.itemcontainer.Mail;
import org.syphercore.gameserver.model.primeshop.PrimeShopBinder;
import org.syphercore.gameserver.model.primeshop.PrimeShopGroup;
import org.syphercore.gameserver.model.primeshop.PrimeShopItem;
import org.syphercore.gameserver.model.primeshop.PrimeShopService;
import org.syphercore.gameserver.model.variables.AccountVariables;
import org.syphercore.gameserver.network.clientpackets.ClientPacket;
import org.syphercore.gameserver.network.serverpackets.primeshop.ExBRBuyProduct;
import org.syphercore.gameserver.network.serverpackets.primeshop.ExBRGamePoint;
import org.syphercore.gameserver.util.Util;

public class RequestBRPresentBuyProduct extends ClientPacket
{
	private static final int HERO_COINS = 23805;
	private static final int MAX_COUNT = 100; // The most the client shop window lets a player enter.
	
	private int _brId;
	private int _count;
	private String _charName;
	private String _mailTitle;
	private String _mailBody;
	
	@Override
	protected void readImpl()
	{
		_brId = readInt();
		_count = readInt();
		_charName = readString();
		_mailTitle = readString();
		_mailBody = readString();
	}
	
	@Override
	protected void runImpl()
	{
		final Player player = getPlayer();
		if (player == null)
		{
			return;
		}
		
		final int receiverId = CharInfoTable.getInstance().getIdByName(_charName);
		if (receiverId <= 0)
		{
			player.sendPacket(new ExBRBuyProduct(ExBrProductReplyType.INVALID_USER));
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
			final long price = (long) item.getPrice() * _count;
			if (price < 1)
			{
				player.sendPacket(new ExBRBuyProduct(ExBrProductReplyType.LACK_OF_POINT));
				player.removeRequest(PrimeShopRequest.class);
				return;
			}
			
			final int paymentId = validatePaymentId(item, price);
			if (paymentId < 0)
			{
				player.sendPacket(new ExBRBuyProduct(ExBrProductReplyType.LACK_OF_POINT));
				player.removeRequest(PrimeShopRequest.class);
				return;
			}
			else if (paymentId > 0)
			{
				if (!player.destroyItemByItemId("PrimeShop-" + item.getBrId(), paymentId, price, player, true))
				{
					player.sendPacket(new ExBRBuyProduct(ExBrProductReplyType.LACK_OF_POINT));
					player.removeRequest(PrimeShopRequest.class);
					return;
				}
			}
			else if (paymentId == 0)
			{
				if ((price > Integer.MAX_VALUE) || !player.tryDeductPrimePoints((int) price))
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
			
			// A gift counts towards the limits of the buyer, otherwise gifts bypass them.
			final AccountVariables accountVariables = player.getAccountVariables();
			if (item.getAccountDailyLimit() > 0)
			{
				final String dailyCountKey = AccountVariables.PRIME_SHOP_PRODUCT_DAILY_COUNT + item.getBrId();
				accountVariables.set(dailyCountKey, accountVariables.getInt(dailyCountKey, 0) + _count);
			}
			if (item.getAccountBuyLimit() > 0)
			{
				final String buyCountKey = AccountVariables.PRIME_SHOP_PRODUCT_COUNT + item.getBrId();
				accountVariables.set(buyCountKey, accountVariables.getInt(buyCountKey, 0) + _count);
			}
			
			player.sendPacket(new ExBRBuyProduct(ExBrProductReplyType.SUCCESS));
			player.sendPacket(new ExBRGamePoint(player));
			
			final Message mail = new Message(receiverId, _mailTitle, _mailBody, MailType.PRIME_SHOP_GIFT);
			final Mail attachement = mail.createAttachments();
			for (PrimeShopItem subItem : item.getItems())
			{
				PrimeShopBinder.deliver(subItem, _count, (itemId, count) -> attachement.addItem("Prime Shop Gift", itemId, count, player, this));
			}
			MailManager.getInstance().sendMessage(mail);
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
		
		// The reply unlocks the gift window, the message alone leaves it waiting.
		if (item.isVipGift())
		{
			player.sendMessage("You cannot gift a Vip Gift!");
			player.sendPacket(new ExBRBuyProduct(ExBrProductReplyType.INVALID_PRODUCT));
			return false;
		}
		
		if (PrimeShopService.isPersonal(item))
		{
			player.sendMessage("This service depends on the character that uses it, so it cannot be sent as a gift.");
			player.sendPacket(new ExBRBuyProduct(ExBrProductReplyType.INVALID_PRODUCT));
			return false;
		}
		
		// The items go by mail, so only the limits of the buyer matter, not the inventory.
		final AccountVariables accountVariables = player.getAccountVariables();
		final int dailyLimit = item.getAccountDailyLimit();
		final int buyLimit = item.getAccountBuyLimit();
		final boolean overDailyLimit = (dailyLimit > 0) && ((count + accountVariables.getInt(AccountVariables.PRIME_SHOP_PRODUCT_DAILY_COUNT + item.getBrId(), 0)) > dailyLimit);
		final boolean overBuyLimit = (buyLimit > 0) && ((count + accountVariables.getInt(AccountVariables.PRIME_SHOP_PRODUCT_COUNT + item.getBrId(), 0)) > buyLimit);
		if (overDailyLimit || overBuyLimit || (item.getVipTier() > player.getVipTier()))
		{
			player.sendPacket(new ExBRBuyProduct(ExBrProductReplyType.SOLD_OUT));
			return false;
		}
		
		return true;
	}
	
	private static int validatePaymentId(PrimeShopGroup item, long amount)
	{
		switch (item.getPaymentType())
		{
			case 0: // Emerge Coin
			{
				return 0;
			}
			case 1: // Adenas
			{
				return Inventory.ADENA_ID;
			}
			case 2: // Hero coins
			{
				return HERO_COINS;
			}
		}
		return -1;
	}
}
