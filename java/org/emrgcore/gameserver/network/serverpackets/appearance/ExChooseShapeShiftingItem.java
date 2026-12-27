package org.emrgcore.gameserver.network.serverpackets.appearance;

import org.emrgcore.commons.network.WritableBuffer;
import org.emrgcore.gameserver.model.item.appearance.AppearanceStone;
import org.emrgcore.gameserver.model.item.appearance.AppearanceTargetType;
import org.emrgcore.gameserver.model.item.appearance.AppearanceType;
import org.emrgcore.gameserver.network.GameClient;
import org.emrgcore.gameserver.network.ServerPackets;
import org.emrgcore.gameserver.network.serverpackets.ServerPacket;

public class ExChooseShapeShiftingItem extends ServerPacket
{
	private final AppearanceType _type;
	private final AppearanceTargetType _targetType;
	private final int _itemId;
	
	public ExChooseShapeShiftingItem(AppearanceStone stone)
	{
		_type = stone.getType();
		_targetType = stone.getTargetTypes().size() > 1 ? AppearanceTargetType.ALL : stone.getTargetTypes().stream().findFirst().get();
		_itemId = stone.getId();
	}
	
	@Override
	public void writeImpl(GameClient client, WritableBuffer buffer)
	{
		ServerPackets.EX_CHOOSE_SHAPE_SHIFTING_ITEM.writeId(this, buffer);
		buffer.writeInt(_targetType != null ? _targetType.ordinal() : 0);
		buffer.writeInt(_type != null ? _type.ordinal() : 0);
		buffer.writeInt(_itemId);
	}
}
