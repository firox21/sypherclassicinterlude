package org.emrgcore.gameserver.network.clientpackets;

import org.emrgcore.gameserver.data.xml.EnchantItemData;
import org.emrgcore.gameserver.model.actor.Player;
import org.emrgcore.gameserver.model.actor.request.EnchantItemRequest;
import org.emrgcore.gameserver.model.item.enchant.EnchantScroll;
import org.emrgcore.gameserver.model.item.instance.Item;
import org.emrgcore.gameserver.network.SystemMessageId;
import org.emrgcore.gameserver.network.serverpackets.ExPutEnchantScrollItemResult;

public class RequestExAddEnchantScrollItem extends ClientPacket
{
	private int _scrollObjectId;
	private int _enchantObjectId;
	
	@Override
	protected void readImpl()
	{
		_scrollObjectId = readInt();
		_enchantObjectId = readInt();
	}
	
	@Override
	protected void runImpl()
	{
		final Player player = getPlayer();
		if (player == null)
		{
			return;
		}
		
		final EnchantItemRequest request = player.getRequest(EnchantItemRequest.class);
		if ((request == null) || request.isProcessing())
		{
			return;
		}
		
		request.setEnchantingItem(_enchantObjectId);
		request.setEnchantingScroll(_scrollObjectId);
		
		final Item item = request.getEnchantingItem();
		final Item scroll = request.getEnchantingScroll();
		if ((item == null) || (scroll == null))
		{
			// message may be custom
			player.sendPacket(SystemMessageId.INAPPROPRIATE_ENCHANT_CONDITIONS);
			player.sendPacket(new ExPutEnchantScrollItemResult(0));
			request.setEnchantingItem(Player.ID_NONE);
			request.setEnchantingScroll(Player.ID_NONE);
			return;
		}
		
		final EnchantScroll scrollTemplate = EnchantItemData.getInstance().getEnchantScroll(scroll);
		if ((scrollTemplate == null))
		{
			// message may be custom
			player.sendPacket(SystemMessageId.INAPPROPRIATE_ENCHANT_CONDITIONS);
			player.sendPacket(new ExPutEnchantScrollItemResult(0));
			request.setEnchantingScroll(Player.ID_NONE);
			return;
		}
		
		request.setTimestamp(System.currentTimeMillis());
		player.sendPacket(new ExPutEnchantScrollItemResult(_scrollObjectId));
	}
}
