package org.syphercore.gameserver.network.clientpackets;

import org.syphercore.gameserver.enums.ShortcutType;
import org.syphercore.gameserver.model.Shortcut;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.network.serverpackets.ShortCutRegister;

public class RequestShortCutReg extends ClientPacket
{
	private ShortcutType _type;
	private int _id;
	private int _slot;
	private int _page;
	private int _level;
	private int _subLevel;
	private int _characterType; // 1 - player, 2 - pet
	
	@Override
	protected void readImpl()
	{
		final int typeId = readInt();
		_type = ShortcutType.values()[(typeId < 1) || (typeId > 6) ? 0 : typeId];
		final int slot = readInt();
		_slot = slot % 12;
		_page = slot / 12;
		_id = readInt();
		_level = readShort();
		_subLevel = readShort(); // Sublevel
		_characterType = readInt();
	}
	
	@Override
	protected void runImpl()
	{
		final Player player = getPlayer();
		if (player == null)
		{
			return;
		}
		
		if ((_page > 19) || (_page < 0))
		{
			return;
		}
		
		final Shortcut sc = new Shortcut(_slot, _page, _type, _id, _level, _subLevel, _characterType);
		player.registerShortCut(sc);
		player.sendPacket(new ShortCutRegister(sc, player));
		player.sendSkillList();
	}
}
