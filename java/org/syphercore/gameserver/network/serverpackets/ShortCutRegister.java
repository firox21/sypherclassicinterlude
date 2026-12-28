package org.syphercore.gameserver.network.serverpackets;

import org.syphercore.commons.network.WritableBuffer;
import org.syphercore.gameserver.model.Shortcut;
import org.syphercore.gameserver.model.VariationInstance;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.item.instance.Item;
import org.syphercore.gameserver.network.GameClient;
import org.syphercore.gameserver.network.ServerPackets;

public class ShortCutRegister extends ServerPacket
{
	private final Player _player;
	private final Shortcut _shortcut;
	
	/**
	 * Register new skill shortcut
	 * @param shortcut
	 * @param player
	 */
	public ShortCutRegister(Shortcut shortcut, Player player)
	{
		_player = player;
		_shortcut = shortcut;
	}
	
	@Override
	public void writeImpl(GameClient client, WritableBuffer buffer)
	{
		ServerPackets.SHORT_CUT_REGISTER.writeId(this, buffer);
		buffer.writeInt(_shortcut.getType().ordinal());
		buffer.writeInt(_shortcut.getSlot() + (_shortcut.getPage() * 12)); // C4 Client
		switch (_shortcut.getType())
		{
			case ITEM:
			{
				buffer.writeInt(_shortcut.getId());
				buffer.writeInt(_shortcut.getCharacterType());
				buffer.writeInt(_shortcut.getSharedReuseGroup());
				buffer.writeInt(0); // unknown
				buffer.writeInt(0); // unknown
				final Item item = _player.getInventory().getItemByObjectId(_shortcut.getId());
				if (item != null)
				{
					final VariationInstance augment = item.getAugmentation();
					if (augment != null)
					{
						buffer.writeInt(augment.getOption1Id());
						buffer.writeInt(augment.getOption2Id());
					}
					else
					{
						buffer.writeInt(0);
						buffer.writeInt(0);
					}
					buffer.writeInt(item.getVisualId());
				}
				else
				{
					buffer.writeInt(0);
					buffer.writeInt(0);
					buffer.writeInt(0);
				}
				
				break;
			}
			case SKILL:
			{
				buffer.writeInt(_shortcut.getId());
				buffer.writeShort(_shortcut.getLevel());
				buffer.writeShort(_shortcut.getSubLevel());
				buffer.writeInt(_shortcut.getSharedReuseGroup());
				buffer.writeByte(0); // C5
				buffer.writeInt(_shortcut.getCharacterType());
				buffer.writeInt(0); // if 1 - cannot use
				buffer.writeInt(0); // reuse delay ?
				break;
			}
			case ACTION:
			case MACRO:
			case RECIPE:
			case BOOKMARK:
			{
				buffer.writeInt(_shortcut.getId());
				buffer.writeInt(_shortcut.getCharacterType());
			}
		}
	}
}
