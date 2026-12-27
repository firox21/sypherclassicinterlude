DROP TABLE IF EXISTS `character_achievs`;
CREATE TABLE IF NOT EXISTS `character_achievs` (
  `charId` int(10) UNSIGNED NOT NULL,
  `missionId` tinyint(3) UNSIGNED NOT NULL,
  `progress` int(10) UNSIGNED NOT NULL DEFAULT 0,
  `claimed` tinyint(1) UNSIGNED NOT NULL DEFAULT 0,
  `periodKey` bigint(20) UNSIGNED NOT NULL DEFAULT 0,
  PRIMARY KEY (`charId`, `missionId`)
) DEFAULT CHARSET=latin1 COLLATE=latin1_general_ci;
