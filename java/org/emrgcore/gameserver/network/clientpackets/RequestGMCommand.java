package org.emrgcore.gameserver.network.clientpackets;

import org.emrgcore.gameserver.data.sql.ClanTable;
import org.emrgcore.gameserver.model.World;
import org.emrgcore.gameserver.model.actor.Player;
import org.emrgcore.gameserver.model.clan.Clan;
import org.emrgcore.gameserver.network.GameClient;
import org.emrgcore.gameserver.network.serverpackets.GMHennaInfo;
import org.emrgcore.gameserver.network.serverpackets.GMViewCharacterInfo;
import org.emrgcore.gameserver.network.serverpackets.GMViewItemList;
import org.emrgcore.gameserver.network.serverpackets.GMViewPledgeInfo;
import org.emrgcore.gameserver.network.serverpackets.GMViewSkillInfo;
import org.emrgcore.gameserver.network.serverpackets.GMViewWarehouseWithdrawList;
import org.emrgcore.gameserver.network.serverpackets.GmViewQuestInfo;

public class RequestGMCommand extends ClientPacket
{
	private String _targetName;
	private int _command;
	
	@Override
	protected void readImpl()
	{
		_targetName = readString();
		_command = readInt();
		// _unknown = readInt();
	}
	
	@Override
	protected void runImpl()
	{
		// prevent non GM or low level GMs from vieweing player stuff
		final GameClient client = getClient();
		if (!client.getPlayer().isGM() || !client.getPlayer().getAccessLevel().allowAltG())
		{
			return;
		}
		
		final Player player = World.getInstance().getPlayer(_targetName);
		final Clan clan = ClanTable.getInstance().getClanByName(_targetName);
		
		// player name was incorrect?
		if ((player == null) && ((clan == null) || (_command != 6)))
		{
			return;
		}
		
		switch (_command)
		{
			case 1: // player status
			{
				client.sendPacket(new GMViewCharacterInfo(player));
				client.sendPacket(new GMHennaInfo(player));
				break;
			}
			case 2: // player clan
			{
				if ((player != null) && (player.getClan() != null))
				{
					client.sendPacket(new GMViewPledgeInfo(player.getClan(), player));
				}
				break;
			}
			case 3: // player skills
			{
				client.sendPacket(new GMViewSkillInfo(player));
				break;
			}
			case 4: // player quests
			{
				client.sendPacket(new GmViewQuestInfo(player));
				break;
			}
			case 5: // player inventory
			{
				client.sendPacket(new GMViewItemList(player));
				client.sendPacket(new GMHennaInfo(player));
				break;
			}
			case 6: // player warehouse
			{
				// GM warehouse view to be implemented
				if (player != null)
				{
					client.sendPacket(new GMViewWarehouseWithdrawList(player));
					// clan warehouse
				}
				else
				{
					client.sendPacket(new GMViewWarehouseWithdrawList(clan));
				}
				break;
			}
		}
	}
}
