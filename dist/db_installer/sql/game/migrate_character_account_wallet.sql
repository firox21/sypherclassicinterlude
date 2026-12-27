-- Migrate Emerge Coin balance to character_account_wallet (game database only).
-- Run once on l2emerge (or your game DB). Does not modify account_gsdata VIP rows.

CREATE TABLE IF NOT EXISTS `character_account_wallet` (
  `charId` INT UNSIGNED NOT NULL,
  `account_name` VARCHAR(45) NOT NULL,
  `char_name` VARCHAR(45) NOT NULL,
  `emerge_coin` INT UNSIGNED NOT NULL DEFAULT 0,
  `vip_expiration` BIGINT UNSIGNED NOT NULL DEFAULT 0,
  `vip_points` INT UNSIGNED NOT NULL DEFAULT 0,
  `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`charId`),
  KEY `idx_account_name` (`account_name`),
  KEY `idx_char_name` (`char_name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

INSERT INTO character_account_wallet (charId, account_name, char_name, emerge_coin, vip_expiration, vip_points)
SELECT c.charId,
  c.account_name,
  c.char_name,
  COALESCE(cpp.points, 0),
  COALESCE(CAST(cv_exp.val AS UNSIGNED), 0),
  COALESCE(CAST(cv_pts.val AS UNSIGNED), 0)
FROM characters c
LEFT JOIN character_premium_points cpp ON cpp.charId = c.charId
LEFT JOIN character_variables cv_exp ON cv_exp.charId = c.charId AND cv_exp.var = 'VipExpiration'
LEFT JOIN character_variables cv_pts ON cv_pts.charId = c.charId AND cv_pts.var = 'VipPoints'
ON DUPLICATE KEY UPDATE
  account_name = VALUES(account_name),
  char_name = VALUES(char_name),
  emerge_coin = GREATEST(character_account_wallet.emerge_coin, VALUES(emerge_coin)),
  vip_expiration = GREATEST(character_account_wallet.vip_expiration, VALUES(vip_expiration)),
  vip_points = GREATEST(character_account_wallet.vip_points, VALUES(vip_points));

-- Backfill wallet rows for all registered characters (zero values retained).
INSERT INTO character_account_wallet (charId, account_name, char_name, emerge_coin, vip_expiration, vip_points)
SELECT c.charId, c.account_name, c.char_name, 0, 0, 0
FROM characters c
ON DUPLICATE KEY UPDATE
  account_name = VALUES(account_name),
  char_name = VALUES(char_name);

-- account_gsdata PRIME_POINTS remains pending website credit until claimed in-game.
-- account_gsdata VipExpiration / VipPoints rows are not removed by this migration.
-- Live VIP authority: character_variables (VipExpiration, VipPoints).
-- Wallet VIP columns mirror character_variables for admin display only.
