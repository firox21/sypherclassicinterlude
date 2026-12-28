package org.syphercore.gameserver.network.clientpackets;

/**
 * @Override protected void readImpl() { _karma = readInt(); _clanId = readInt(); _message = readString(); }
 * @Override protected void runImpl() { final Player player = getPlayer(); if ((player == null) || (player.getClan() != null)) { return; } final Clan clan = ClanTable.getInstance().getClan(_clanId); if (clan == null) { return; } final PledgeApplicantInfo info = new
 *           PledgeApplicantInfo(player.getObjectId(), player.getName(), player.getLevel(), _karma, _clanId, _message); if (ClanEntryManager.getInstance().addPlayerApplicationToClan(_clanId, info)) { player.sendPacket(new ExPledgeRecruitApplyInfo(ClanEntryStatus.WAITING)); final Player clanLeader =
 *           World.getInstance().getPlayer(clan.getLeaderId()); if (clanLeader != null) { clanLeader.sendPacket(ExPledgeWaitingListAlarm.STATIC_PACKET); } } else { final SystemMessage sm = new
 *           SystemMessage(SystemMessageId.YOU_MAY_APPLY_FOR_ENTRY_AFTER_S1_MINUTE_S_DUE_TO_CANCELLING_YOUR_APPLICATION); sm.addLong(ClanEntryManager.getInstance().getPlayerLockTime(player.getObjectId())); player.sendPacket(sm); } } }
 */