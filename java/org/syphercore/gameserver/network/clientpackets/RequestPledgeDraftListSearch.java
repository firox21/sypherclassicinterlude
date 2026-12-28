package org.syphercore.gameserver.network.clientpackets;

/**
 * @Override protected void readImpl() { _levelMin = CommonUtil.constrain(readInt(), 0, 107); _levelMax = CommonUtil.constrain(readInt(), 0, 107); _classId = readInt(); _query = readString(); _sortBy = readInt(); _descending = readInt() == 2; }
 * @Override protected void runImpl() { final Player player = getPlayer(); if (player == null) { return; } if (_query.isEmpty()) { player.sendPacket(new ExPledgeDraftListSearch(ClanEntryManager.getInstance().getSortedWaitingList(_levelMin, _levelMax, _classId, _sortBy, _descending))); } else {
 *           player.sendPacket(new ExPledgeDraftListSearch(ClanEntryManager.getInstance().queryWaitingListByName(_query.toLowerCase()))); } } }
 */