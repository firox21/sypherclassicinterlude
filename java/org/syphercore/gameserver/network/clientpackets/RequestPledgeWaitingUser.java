package org.syphercore.gameserver.network.clientpackets;

/**
 * @Override protected void readImpl() { _clanId = readInt(); _playerId = readInt(); }
 * @Override protected void runImpl() { final Player player = getPlayer(); if ((player == null) || (player.getClanId() != _clanId)) { return; } final PledgeApplicantInfo infos = ClanEntryManager.getInstance().getPlayerApplication(_clanId, _playerId); if (infos == null) { player.sendPacket(new
 *           ExPledgeWaitingList(_clanId)); } else { player.sendPacket(new ExPledgeWaitingUser(infos)); } } }
 */