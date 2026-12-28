package org.syphercore.gameserver.network.serverpackets;

/**
 * @Override public void writeImpl(GameClient client, WritableBuffer buffer) { ServerPackets.EX_PLEDGE_DRAFT_LIST_SEARCH.writeId(this, buffer); buffer.writeInt(_pledgeRecruitList.size()); for (PledgeWaitingInfo prl : _pledgeRecruitList) { buffer.writeInt(prl.getPlayerId());
 *           buffer.writeString(prl.getPlayerName()); buffer.writeInt(prl.getKarma()); buffer.writeInt(prl.getPlayerClassId()); buffer.writeInt(prl.getPlayerLvl()); } } }
 */