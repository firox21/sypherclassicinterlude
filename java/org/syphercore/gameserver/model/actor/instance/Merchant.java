package org.syphercore.gameserver.model.actor.instance;

import org.syphercore.Config;
import org.syphercore.gameserver.data.xml.BuyListData;
import org.syphercore.gameserver.enums.InstanceType;
import org.syphercore.gameserver.enums.TaxType;
import org.syphercore.gameserver.model.actor.Creature;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.actor.templates.NpcTemplate;
import org.syphercore.gameserver.model.buylist.ProductList;
import org.syphercore.gameserver.network.serverpackets.ActionFailed;
import org.syphercore.gameserver.network.serverpackets.BuyList;
import org.syphercore.gameserver.network.serverpackets.ExBuySellList;

public class Merchant extends Folk
{
	/** Buylist used for sell/refund list-id binding on NPCs that share the Emerge Manager dye list. */
	private static final int EMERGE_MANAGER_BUYLIST_ID = 999999;

	public Merchant(NpcTemplate template)
	{
		super(template);
		setInstanceType(InstanceType.Merchant);
	}
	
	@Override
	public boolean isAutoAttackable(Creature attacker)
	{
		if (attacker.isMonster())
		{
			return true;
		}
		return super.isAutoAttackable(attacker);
	}
	
	@Override
	public String getHtmlPath(int npcId, int value, Player player)
	{
		String pom;
		if (value == 0)
		{
			pom = Integer.toString(npcId);
		}
		else
		{
			pom = npcId + "-" + value;
		}
		return "data/html/merchant/" + pom + ".htm";
	}
	
	public void showBuyWindow(Player player, int value)
	{
		showBuyWindow(player, value, true);
	}
	
	public void showBuyWindow(Player player, int value, boolean applyCastleTax)
	{
		final ProductList buyList = BuyListData.getInstance().getBuyList(value);
		if (buyList == null)
		{
			LOGGER.warning("BuyList not found! BuyListId:" + value);
			player.sendPacket(ActionFailed.STATIC_PACKET);
			return;
		}
		
		if (!buyList.isNpcAllowed(getId()))
		{
			LOGGER.warning("Npc not allowed in BuyList! BuyListId:" + value + " NpcId:" + getId());
			player.sendPacket(ActionFailed.STATIC_PACKET);
			return;
		}
		
		player.setInventoryBlockingStatus(true);
		player.setLastFolkNPC(this);
		player.setTarget(this);

		player.sendPacket(new BuyList(buyList, player, (applyCastleTax) ? getCastleTaxRate(TaxType.BUY) : 0));
		player.sendPacket(new ExBuySellList(player, false));
	}

	/**
	 * Opens the standard merchant sell/refund window.
	 * Uses the same list-id binding and packet order as {@link #showBuyWindow}, but without displaying shop stock on the Buy tab.
	 * @param player the player opening the sell window
	 */
	public void showSellWindow(Player player)
	{
		if (!Config.ALT_GAME_KARMA_PLAYER_CAN_SHOP && (player.getReputation() < 0))
		{
			player.sendPacket(ActionFailed.STATIC_PACKET);
			return;
		}

		final int listId = getSellListId();
		final ProductList registeredList = BuyListData.getInstance().getBuyList(listId);
		if ((registeredList == null) || !registeredList.isNpcAllowed(getId()))
		{
			LOGGER.warning("Sell list binding not found or NPC not allowed! BuyListId:" + listId + " NpcId:" + getId());
			player.sendPacket(ActionFailed.STATIC_PACKET);
			return;
		}

		player.setInventoryBlockingStatus(true);
		player.setLastFolkNPC(this);
		player.setTarget(this);

		// Must match showBuyWindow order: BuyList first, then ExBuySellList.
		// Reversing clears SellTopList in the client (HandleOpenWindow("buy") calls Clear()).
		final ProductList emptyBuyDisplay = new ProductList(listId);
		emptyBuyDisplay.addAllowedNpc(getId());
		player.sendPacket(new BuyList(emptyBuyDisplay, player, 0));
		player.sendPacket(new ExBuySellList(player, false));
	}

	/**
	 * @return buylist id used for sell/refund packet binding for this merchant.
	 */
	protected int getSellListId()
	{
		if (getId() == 55555)
		{
			return EMERGE_MANAGER_BUYLIST_ID;
		}
		return getId() * 100;
	}

	@Override
	public void onBypassFeedback(Player player, String command)
	{
		if (canInteract(player) && command.startsWith("Sell"))
		{
			showSellWindow(player);
			return;
		}
		super.onBypassFeedback(player, command);
	}
}
