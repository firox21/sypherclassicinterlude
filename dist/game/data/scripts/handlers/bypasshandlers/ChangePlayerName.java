package handlers.bypasshandlers;

import org.emrgcore.gameserver.data.sql.CharInfoTable;
import org.emrgcore.gameserver.instancemanager.CharacterPremiumPointsManager;
import org.emrgcore.gameserver.handler.IBypassHandler;
import org.emrgcore.gameserver.model.Party;
import org.emrgcore.gameserver.model.actor.Creature;
import org.emrgcore.gameserver.model.actor.Player;
import org.emrgcore.gameserver.model.clan.Clan;
import org.emrgcore.gameserver.model.itemcontainer.PlayerInventory;
import org.emrgcore.gameserver.network.serverpackets.PartySmallWindowAll;
import org.emrgcore.gameserver.network.serverpackets.PartySmallWindowDeleteAll;
import org.emrgcore.gameserver.util.Util;

public class ChangePlayerName implements IBypassHandler
{
	private static final int NAME_CHANGE_TICKET = 23622;
	
	private static final String[] COMMANDS =
	{
		"ChangePlayerName"
	};
	
	@Override
	public boolean useBypass(String command, Player player, Creature target)
	{
		// Need to have at least one Name Change Ticket in order to proceed.
		final PlayerInventory inventory = player.getInventory();
		if (inventory.getAllItemsByItemId(NAME_CHANGE_TICKET).isEmpty())
		{
			return false;
		}
		
		final String newName = command.split(" ")[1].trim();
		if (!Util.isAlphaNumeric(newName))
		{
			player.sendMessage("Name must only contain alphanumeric characters.");
			return false;
		}
		if (CharInfoTable.getInstance().doesCharNameExist(newName))
		{
			player.sendMessage("Name " + newName + " already exists.");
			return false;
		}
		
		// Destroy item.
		player.destroyItemByItemId("ChangePlayerName to " + newName, NAME_CHANGE_TICKET, 1, player, true);
		
		// Set name and proceed.
		player.setName(newName);
		CharInfoTable.getInstance().addName(player);
		player.storeMe();
		CharacterPremiumPointsManager.getInstance().syncWalletIdentity(player.getObjectId(), player.getAccountName(), player.getName());
		
		player.sendMessage("Your name has been changed.");
		player.broadcastUserInfo();
		
		if (player.isInParty())
		{
			// Delete party window for other party members
			final Party party = player.getParty();
			party.broadcastToPartyMembers(player, PartySmallWindowDeleteAll.STATIC_PACKET);
			for (Player member : party.getMembers())
			{
				// And re-add
				if (member != player)
				{
					member.sendPacket(new PartySmallWindowAll(member, party));
				}
			}
		}
		final Clan clan = player.getClan();
		if (clan != null)
		{
			clan.broadcastClanStatus();
		}
		
		return true;
	}
	
	@Override
	public String[] getBypassList()
	{
		return COMMANDS;
	}
}
