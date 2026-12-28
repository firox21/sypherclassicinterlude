
/*
 * package org.syphercore.gameserver.enums; import java.util.function.Function; import org.syphercore.gameserver.data.xml.ClanRewardData; import org.syphercore.gameserver.model.clan.Clan; import org.syphercore.gameserver.model.clan.ClanRewardBonus; /**
 * Function<Clan, Integer> pointsFunction) { _clientId = clientId; _mask = 1 << clientId; _pointsFunction = pointsFunction; } public int getClientId() { return _clientId; } public int getMask() { return _mask; } public ClanRewardBonus getAvailableBonus(Clan clan) { ClanRewardBonus availableBonus =
 * null; for (ClanRewardBonus bonus : ClanRewardData.getInstance().getClanRewardBonuses(this)) { if (bonus.getRequiredAmount() <= _pointsFunction.apply(clan)) { if ((availableBonus == null) || (availableBonus.getLevel() < bonus.getLevel())) { availableBonus = bonus; } } } return availableBonus; }
 * public static int getDefaultMask() { int mask = 0; for (ClanRewardType type : values()) { mask |= type.getMask(); } return mask; } }
 */