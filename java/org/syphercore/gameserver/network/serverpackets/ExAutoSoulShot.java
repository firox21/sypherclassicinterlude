package org.syphercore.gameserver.network.serverpackets;

import org.syphercore.commons.network.WritableBuffer;
import org.syphercore.gameserver.data.xml.ItemData;
import org.syphercore.gameserver.model.item.ItemTemplate;
import org.syphercore.gameserver.network.GameClient;
import org.syphercore.gameserver.network.ServerPackets;

public class ExAutoSoulShot extends ServerPacket
{
	private final int _itemId;
	private final int _enable;
	private final int _type;
	
	/**
	 * @param itemId the shot item id
	 * @param enable {@code true} to show the shot as active
	 */
	public ExAutoSoulShot(int itemId, boolean enable)
	{
		this(itemId, enable ? 1 : 0, getSlot(itemId));
	}
	
	/**
	 * @param itemId the shot item id
	 * @param enable 0: off, 1: on, 2: off and 3: on for a shot the player picked by hand
	 * @param type the shot slot of the client, see {@link #getSlot(int)}
	 */
	public ExAutoSoulShot(int itemId, int enable, int type)
	{
		_itemId = itemId;
		_enable = enable;
		_type = type;
	}
	
	/**
	 * @param itemId the shot item id
	 * @return the client slot of the shot, 0: soulshot, 1: spiritshot, 2: beast soulshot, 3: beast spiritshot
	 */
	public static int getSlot(int itemId)
	{
		final ItemTemplate template = ItemData.getInstance().getTemplate(itemId);
		if (template == null)
		{
			return 0;
		}
		
		switch (template.getDefaultAction())
		{
			case SPIRITSHOT:
			{
				return 1;
			}
			case SUMMON_SOULSHOT:
			{
				return 2;
			}
			case SUMMON_SPIRITSHOT:
			{
				return 3;
			}
			default:
			{
				return 0;
			}
		}
	}
	
	@Override
	public void writeImpl(GameClient client, WritableBuffer buffer)
	{
		ServerPackets.EX_AUTO_SOUL_SHOT.writeId(this, buffer);
		buffer.writeInt(_itemId);
		buffer.writeInt(_enable);
		buffer.writeInt(_type);
	}
}
