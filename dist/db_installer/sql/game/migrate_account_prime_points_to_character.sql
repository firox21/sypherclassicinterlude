-- Emerge Coin: per-character balance table (game database only).
-- Run on the same database as characters and account_gsdata (e.g. l2emerge).

CREATE TABLE IF NOT EXISTS `character_premium_points` (
  `charId` INT UNSIGNED NOT NULL,
  `points` INT UNSIGNED NOT NULL DEFAULT 0,
  PRIMARY KEY (`charId`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- account_gsdata row usage (game-side):
--   PRIME_POINTS    = pending website Emerge Coin credit (claimed into character_account_wallet.emerge_coin on login/Prime Shop)
--   VipExpiration   = legacy/account row; live VIP expiration is stored in character_variables (unchanged by claim)
--   VipPoints       = legacy/account row; live VIP points are stored in character_variables (unchanged by claim)
--
-- Claim logic deletes only: account_name + var = 'PRIME_POINTS'
-- Claim logic never deletes VipExpiration, VipPoints, or other account_gsdata rows.
--
-- account_gsdata already enforces one row per (account_name, var) via PRIMARY KEY (account_name, var).
-- No additional UNIQUE index is required unless your schema differs from dist/db_installer/sql/game/account_gsdata.sql.
