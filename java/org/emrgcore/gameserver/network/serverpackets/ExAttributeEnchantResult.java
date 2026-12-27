package org.emrgcore.gameserver.network.serverpackets;

import org.emrgcore.commons.network.WritableBuffer;
import org.emrgcore.gameserver.enums.AttributeType;
import org.emrgcore.gameserver.network.GameClient;
import org.emrgcore.gameserver.network.ServerPackets;

public class ExAttributeEnchantResult extends ServerPacket
{
	private final int _result;
	private final boolean _isWeapon;
	private final int _type;
	private final int _before;
	private final int _after;
	private final int _successCount;
	private final int _failedCount;
	
	public ExAttributeEnchantResult(int result, boolean isWeapon, AttributeType type, int before, int after, int successCount, int failedCount)
	{
		_result = result;
		_isWeapon = isWeapon;
		_type = type.getClientId();
		_before = before;
		_after = after;
		_successCount = successCount;
		_failedCount = failedCount;
	}
	
	@Override
	public void writeImpl(GameClient client, WritableBuffer buffer)
	{
		ServerPackets.EX_ATTRIBUTE_ENCHANT_RESULT.writeId(this, buffer);
		buffer.writeInt(_result);
		buffer.writeByte(_isWeapon);
		buffer.writeShort(_type);
		buffer.writeShort(_before);
		buffer.writeShort(_after);
		buffer.writeShort(_successCount);
		buffer.writeShort(_failedCount);
	}
}
