package org.syphercore.gameserver.network.clientpackets;

/**
 * @Override protected void readImpl() { }
 * @Override protected void runImpl() { final Player player = getPlayer(); if ((player == null) || (player.getClan() != null)) { return; } final int clanId = ClanEntryManager.getInstance().getClanIdForPlayerApplication(player.getObjectId()); if (clanId > 0) { player.sendPacket(new
 *           ExPledgeWaitingListApplied(clanId, player.getObjectId())); } } }
 */