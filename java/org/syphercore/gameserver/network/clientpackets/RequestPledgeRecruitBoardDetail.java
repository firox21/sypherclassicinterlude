package org.syphercore.gameserver.network.clientpackets;

/**
 * @Override protected void readImpl() { _clanId = readInt(); }
 * @Override protected void runImpl() { final Player player = getPlayer(); if (player == null) { return; } final PledgeRecruitInfo pledgeRecruitInfo = ClanEntryManager.getInstance().getClanById(_clanId); if (pledgeRecruitInfo == null) { return; } player.sendPacket(new
 *           ExPledgeRecruitBoardDetail(pledgeRecruitInfo)); } }
 */