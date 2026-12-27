
/*
 * package org.emrgcore.gameserver.network.clientpackets.vip; import org.emrgcore.gameserver.model.actor.Player; import org.emrgcore.gameserver.network.clientpackets.ClientPacket; import org.emrgcore.gameserver.network.serverpackets.vip.ReceiveVipLuckyGameInfo; public class
 * RequestVipLuckGameInfo extends ClientPacket {
 * @Override protected void readImpl() { }
 * @Override protected void runImpl() { final Player player = getPlayer(); if (player == null) { return; } player.sendPacket(new ReceiveVipLuckyGameInfo(player)); } }
 */