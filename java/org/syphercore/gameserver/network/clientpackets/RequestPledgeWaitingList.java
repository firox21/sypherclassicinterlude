package org.syphercore.gameserver.network.clientpackets;

/**
 * @Override protected void readImpl() { _clanId = readInt(); }
 * @Override protected void runImpl() { final Player player = getPlayer(); if ((player == null) || (player.getClanId() != _clanId)) { return; } player.sendPacket(new ExPledgeWaitingList(_clanId)); } }
 */