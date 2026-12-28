package org.syphercore.gameserver.network;

import java.util.logging.Logger;

import org.syphercore.commons.network.PacketHandler;
import org.syphercore.commons.network.ReadableBuffer;
import org.syphercore.commons.network.ReadablePacket;
import org.syphercore.commons.util.CommonUtil;
import org.syphercore.gameserver.network.clientpackets.RequestBookMarkSlotInfo;
import org.syphercore.gameserver.network.clientpackets.RequestChangeBookMarkSlot;
import org.syphercore.gameserver.network.clientpackets.RequestDeleteBookMarkSlot;
import org.syphercore.gameserver.network.clientpackets.RequestModifyBookMarkSlot;
import org.syphercore.gameserver.network.clientpackets.RequestSaveBookMarkSlot;
import org.syphercore.gameserver.network.clientpackets.RequestTeleportBookMark;

public class GamePacketHandler implements PacketHandler<GameClient> {
	private static final Logger LOGGER = Logger.getLogger(GamePacketHandler.class.getName());

	public @Override final ReadablePacket<GameClient> handlePacket(final ReadableBuffer buffer, final GameClient client) {
		// Read packet id.
		final int packetId;
		try {
			packetId = Byte.toUnsignedInt(buffer.readByte());
		} catch (final Exception e) {
			LOGGER.warning("PacketHandler: Problem receiving packet id from " + client);
			LOGGER.warning(CommonUtil.getStackTrace(e));
			client.closeNow();
			return null;
		}
		if (packetId == 0xD0) {
			final int exPacketId = Short.toUnsignedInt(buffer.readShort());
			if (exPacketId < 0 || exPacketId >= ExClientPackets.PACKET_ARRAY.length)
				return null;
			final ExClientPackets packetEnum = ExClientPackets.PACKET_ARRAY[exPacketId];
			if (packetEnum == null || !packetEnum.getConnectionStates().contains(client.getConnectionState()))
				return null;
			// Ex bookmark packet.
			if (exPacketId == 0x4E) {
				final int subId = buffer.readInt();
				return switch (subId) {
					case 0 -> new RequestBookMarkSlotInfo();
					case 1 -> new RequestSaveBookMarkSlot();
					case 2 -> new RequestModifyBookMarkSlot();
					case 3 -> new RequestDeleteBookMarkSlot();
					case 4 -> new RequestTeleportBookMark();
					case 5 -> new RequestChangeBookMarkSlot();
					default -> null;
				};
			}

			// Create new ClientPacket.
			return packetEnum.newPacket();
		}

		// Check if packet id is within valid range.
		if (packetId < 0 || packetId >= ClientPackets.PACKET_ARRAY.length)
			return null;

		// Find packet enum.
		final ClientPackets packetEnum = ClientPackets.PACKET_ARRAY[packetId];
		// Check connection state.
		if ((packetEnum == null) || !packetEnum.getConnectionStates().contains(client.getConnectionState()))
			return null;

		// Create new ClientPacket.
		return packetEnum.newPacket();
	}
}