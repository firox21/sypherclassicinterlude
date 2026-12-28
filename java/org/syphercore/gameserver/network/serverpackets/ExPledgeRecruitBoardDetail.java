package org.syphercore.gameserver.network.serverpackets;

/**
 * @Override public void writeImpl(GameClient client, WritableBuffer buffer) { ServerPackets.EX_PLEDGE_RECRUIT_BOARD_DETAIL.writeId(this, buffer); buffer.writeInt(_pledgeRecruitInfo.getClanId()); buffer.writeInt(_pledgeRecruitInfo.getKarma()); buffer.writeString(_pledgeRecruitInfo.getInformation());
 *           buffer.writeString(_pledgeRecruitInfo.getDetailedInformation()); buffer.writeInt(_pledgeRecruitInfo.getApplicationType()); buffer.writeInt(_pledgeRecruitInfo.getRecruitType()); } }
 */