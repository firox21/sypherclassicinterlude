package handlers.admincommandhandlers;

import org.syphercore.gameserver.data.xml.OptionData;
import org.syphercore.gameserver.handler.IAdminCommandHandler;
import org.syphercore.gameserver.model.VariationInstance;
import org.syphercore.gameserver.model.WorldObject;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.item.instance.Item;
import org.syphercore.gameserver.model.options.Options;
import org.syphercore.gameserver.network.SystemMessageId;
import org.syphercore.gameserver.util.BuilderUtil;

public class AdminAugment implements IAdminCommandHandler
{
	private static final String[] ADMIN_COMMANDS =
	{
		"admin_augment"
	};
	
	@Override
	public boolean useAdminCommand(String command, Player activeChar)
	{
		final String[] splitCommand = command.trim().split(" ");
		if (splitCommand.length < 4)
		{
			BuilderUtil.sendSysMessage(activeChar, "Usage: //augment <item id> <augment slot> <option id>");
			return false;
		}
		
		final WorldObject target = activeChar.getTarget() != null ? activeChar.getTarget() : activeChar;
		if (!target.isPlayer())
		{
			activeChar.sendPacket(SystemMessageId.INVALID_TARGET);
			return false;
		}
		
		final int itemId;
		try
		{
			itemId = Integer.parseInt(splitCommand[1]);
		}
		catch (Exception e)
		{
			BuilderUtil.sendSysMessage(activeChar, "No item with id " + splitCommand[1]);
			return false;
		}
		
		final Player player = target.asPlayer();
		final Item item = player.getInventory().getPaperdollItemByItemId(itemId);
		if (item == null)
		{
			BuilderUtil.sendSysMessage(activeChar, "No equipped item with id " + splitCommand[1]);
			return false;
		}
		
		final int optionId;
		try
		{
			optionId = Integer.parseInt(splitCommand[3]);
		}
		catch (Exception e)
		{
			BuilderUtil.sendSysMessage(activeChar, "No option with id " + splitCommand[3]);
			return false;
		}
		
		final boolean firstSlot = !splitCommand[2].equals("2");
		final Options option = OptionData.getInstance().getOptions(optionId);
		final VariationInstance newVariation;
		if (item.isAugmented())
		{
			final VariationInstance oldVariation = item.getAugmentation();
			if (firstSlot)
			{
				newVariation = new VariationInstance(0, option, OptionData.getInstance().getOptions(oldVariation.getOption2Id()));
			}
			else
			{
				newVariation = new VariationInstance(0, OptionData.getInstance().getOptions(oldVariation.getOption1Id()), option);
			}
			item.removeAugmentation();
		}
		else if (firstSlot)
		{
			newVariation = new VariationInstance(0, option, null);
		}
		else
		{
			newVariation = new VariationInstance(0, null, option);
		}
		
		item.setAugmentation(newVariation, true);
		player.sendItemList(false);
		return true;
	}
	
	@Override
	public String[] getAdminCommandList()
	{
		return ADMIN_COMMANDS;
	}
}
