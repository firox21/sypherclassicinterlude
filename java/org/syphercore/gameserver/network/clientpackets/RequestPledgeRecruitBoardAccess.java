package org.syphercore.gameserver.network.clientpackets;

/**
 * @Override protected void readImpl() { _applyType = readInt(); _karma = readInt(); _information = readString(); _datailedInformation = readString(); _applicationType = readInt(); // 0 - Allow, 1 - Public _recruitingType = readInt(); // 0 - Main clan }
 * @Override protected void runImpl() { final Player player = getPlayer(); if (player == null) { return; } final Clan clan = player.getClan(); if (clan == null) { player.sendPacket(SystemMessageId.ONLY_THE_CLAN_LEADER_OR_SOMEONE_WITH_RANK_MANAGEMENT_AUTHORITY_MAY_REGISTER_THE_CLAN); return; } if
 *           (!player.hasClanPrivilege(ClanPrivilege.CL_MANAGE_RANKS)) { player.sendPacket(SystemMessageId.ONLY_THE_CLAN_LEADER_OR_SOMEONE_WITH_RANK_MANAGEMENT_AUTHORITY_MAY_REGISTER_THE_CLAN); return; } final PledgeRecruitInfo pledgeRecruitInfo = new PledgeRecruitInfo(clan.getId(), _karma,
 *           _information, _datailedInformation, _applicationType, _recruitingType); switch (_applyType) { case 0: // remove { ClanEntryManager.getInstance().removeFromClanList(clan.getId()); break; } case 1: // add { if (ClanEntryManager.getInstance().addToClanList(clan.getId(), pledgeRecruitInfo))
 *           { player.sendPacket(SystemMessageId.ENTRY_APPLICATION_COMPLETE_USE_ENTRY_APPLICATION_INFO_TO_CHECK_OR_CANCEL_YOUR_APPLICATION_APPLICATION_IS_AUTOMATICALLY_CANCELLED_AFTER_30_DAYS_IF_YOU_CANCEL_APPLICATION_YOU_CANNOT_APPLY_AGAIN_FOR_5_MINUTES); } else { final SystemMessage sm = new
 *           SystemMessage(SystemMessageId.YOU_MAY_APPLY_FOR_ENTRY_AFTER_S1_MINUTE_S_DUE_TO_CANCELLING_YOUR_APPLICATION); sm.addLong(ClanEntryManager.getInstance().getClanLockTime(clan.getId())); player.sendPacket(sm); } break; } case 2: // update { if
 *           (ClanEntryManager.getInstance().updateClanList(clan.getId(), pledgeRecruitInfo)) {
 *           player.sendPacket(SystemMessageId.ENTRY_APPLICATION_COMPLETE_USE_ENTRY_APPLICATION_INFO_TO_CHECK_OR_CANCEL_YOUR_APPLICATION_APPLICATION_IS_AUTOMATICALLY_CANCELLED_AFTER_30_DAYS_IF_YOU_CANCEL_APPLICATION_YOU_CANNOT_APPLY_AGAIN_FOR_5_MINUTES); } else { final SystemMessage sm = new
 *           SystemMessage(SystemMessageId.YOU_MAY_APPLY_FOR_ENTRY_AFTER_S1_MINUTE_S_DUE_TO_CANCELLING_YOUR_APPLICATION); sm.addLong(ClanEntryManager.getInstance().getClanLockTime(clan.getId())); player.sendPacket(sm); } break; } } } }
 */