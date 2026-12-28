package org.syphercore.gameserver.network.clientpackets;

/**
 * @Override protected void readImpl() { _clanLevel = readInt(); _karma = readInt(); _type = readInt(); _query = readString(); _sort = readInt(); _descending = readInt() == 2; _page = readInt(); _applicationType = readInt(); // Helios }
 * @Override protected void runImpl() { final Player player = getPlayer(); if (player == null) { return; } if (_query.isEmpty()) { if ((_karma < 0) && (_clanLevel < 0)) { player.sendPacket(new ExPledgeRecruitBoardSearch(ClanEntryManager.getInstance().getUnSortedClanList(), _page)); } else {
 *           player.sendPacket(new ExPledgeRecruitBoardSearch(ClanEntryManager.getInstance().getSortedClanList(_clanLevel, _karma, _sort, _descending), _page)); } } else { player.sendPacket(new ExPledgeRecruitBoardSearch(ClanEntryManager.getInstance().getSortedClanListByName(_query.toLowerCase(),
 *           _type), _page)); } } }
 */
