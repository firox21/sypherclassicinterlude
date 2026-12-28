package org.syphercore.gameserver.network.serverpackets;

/**
 *         ClanEntryManager.getInstance().getPlayerApplication(clanId, playerId); _pledgeRecruitInfo = ClanEntryManager.getInstance().getClanById(clanId); }
 * @Override public void writeImpl(GameClient client, WritableBuffer buffer) { ServerPackets.EX_PLEDGE_WAITING_LIST_APPLIED.writeId(this, buffer); buffer.writeInt(_pledgeRecruitInfo.getClan().getId()); buffer.writeString(_pledgeRecruitInfo.getClan().getName());
 *           buffer.writeString(_pledgeRecruitInfo.getClan().getLeaderName()); buffer.writeInt(_pledgeRecruitInfo.getClan().getLevel()); buffer.writeInt(_pledgeRecruitInfo.getClan().getMembersCount()); buffer.writeInt(_pledgeRecruitInfo.getKarma());
 *           buffer.writeString(_pledgeRecruitInfo.getInformation()); buffer.writeString(_pledgePlayerRecruitInfo.getMessage()); } }
 */