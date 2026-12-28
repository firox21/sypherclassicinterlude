package org.syphercore.gameserver.network.serverpackets;

/**
 * @Override public void writeImpl(GameClient client, WritableBuffer buffer) { ServerPackets.EX_PLEDGE_WAITING_LIST.writeId(this, buffer); buffer.writeInt(_pledgePlayerRecruitInfos.size()); for (PledgeApplicantInfo recruitInfo : _pledgePlayerRecruitInfos.values()) {
 *           buffer.writeInt(recruitInfo.getPlayerId()); buffer.writeString(recruitInfo.getPlayerName()); buffer.writeInt(recruitInfo.getClassId()); buffer.writeInt(recruitInfo.getPlayerLvl()); } } }
 */