-- character_account_wallet admin reference (game database)
--
-- LIVE VIP SOURCE (authoritative):
--   character_variables WHERE var IN ('VipExpiration', 'VipPoints')
--
-- WALLET VIP COLUMNS (mirror/display only):
--   character_account_wallet.vip_expiration
--   character_account_wallet.vip_points
--   Editing these alone does NOT remove in-game VIP.
--
-- LIVE EMERGE COIN SOURCE (authoritative):
--   character_account_wallet.emerge_coin
--
-- Safe VIP removal (offline or before relog):
--   DELETE FROM character_variables WHERE charId = ? AND var IN ('VipExpiration', 'VipPoints');
--   UPDATE character_account_wallet SET vip_expiration = 0, vip_points = 0 WHERE charId = ?;
--
-- In-game safe removal (also refreshes online player memory):
--   VipManager.getInstance().removeVipStatus(charId);

-- Full wallet table (all registered characters)
SELECT charId, account_name, char_name, emerge_coin, vip_expiration, vip_points, updated_at
FROM character_account_wallet
ORDER BY updated_at DESC;

-- Optional filter: characters with active wallet or VIP mirror data
SELECT charId, account_name, char_name, emerge_coin, vip_expiration, vip_points, updated_at
FROM character_account_wallet
WHERE emerge_coin > 0
   OR vip_expiration > 0
   OR vip_points > 0
ORDER BY updated_at DESC;
