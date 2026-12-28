package org.syphercore.gameserver.network.serverpackets.vip;

import java.util.Collection;

import org.syphercore.Config;
import org.syphercore.commons.network.WritableBuffer;
import org.syphercore.gameserver.data.xml.PrimeShopData;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.primeshop.PrimeShopGroup;
import org.syphercore.gameserver.model.primeshop.PrimeShopItem;
import org.syphercore.gameserver.network.GameClient;
import org.syphercore.gameserver.network.ServerPackets;
import org.syphercore.gameserver.network.serverpackets.ServerPacket;

public class ReceiveVipProductList extends ServerPacket
{
	private static final int REWARD_COIN_CATEGORY = 15;
	
	private final Player _player;
	
	public ReceiveVipProductList(Player player)
	{
		_player = player;
	}
	
	@Override
	public void writeImpl(GameClient client, WritableBuffer buffer)
	{
		if (!Config.VIP_SYSTEM_ENABLED)
		{
			return;
		}
		
		final Collection<PrimeShopGroup> products = PrimeShopData.getInstance().getPrimeItems().values();
		final PrimeShopGroup gift = PrimeShopData.getInstance().getVipGiftOfTier(_player.getVipTier());
		ServerPackets.RECIVE_VIP_PRODUCT_LIST.writeId(this, buffer);
		buffer.writeLong(_player.getAdena());
		buffer.writeLong(_player.getGoldCoin()); // Gold Coin Amount
		buffer.writeLong(_player.getSilverCoin()); // Silver Coin Amount
		buffer.writeByte(products.stream().anyMatch(product -> product.getCat() == REWARD_COIN_CATEGORY) ? 1 : 0); // Show Reward tab
		if (gift != null)
		{
			buffer.writeInt(products.size() + 1);
			writeProduct(gift, buffer);
		}
		else
		{
			buffer.writeInt(products.size());
		}
		for (PrimeShopGroup product : products)
		{
			writeProduct(product, buffer);
		}
	}
	
	private void writeProduct(PrimeShopGroup product, WritableBuffer buffer)
	{
		buffer.writeInt(product.getBrId());
		buffer.writeByte(product.getCat());
		buffer.writeByte(product.getPaymentType());
		buffer.writeInt(product.getPrice()); // L2 Coin | Gold Coin seems to use the same field based on payment type
		buffer.writeInt(product.getSilverCoin());
		buffer.writeByte(product.getPanelType()); // NEW - 6; HOT - 5 ... Unk
		buffer.writeByte(product.getVipTier());
		buffer.writeByte(10);
		buffer.writeByte(product.getItems().size());
		for (PrimeShopItem item : product.getItems())
		{
			buffer.writeInt(item.getId());
			buffer.writeInt((int) item.getCount());
		}
	}
}
