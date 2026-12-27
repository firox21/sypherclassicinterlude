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

-- One row per registered character (created on login / wallet access).
-- emerge_coin: authoritative live balance for Prime Shop (Emerge Coin).
-- vip_expiration / vip_points: mirror from character_variables (VipExpiration, VipPoints) for admin display only.
--   Live VIP authority is character_variables. Editing wallet VIP columns alone does not remove in-game VIP.
--   Use VipManager.removeVipStatus(charId) in-game, or delete character_variables VIP rows and clear wallet mirror.
