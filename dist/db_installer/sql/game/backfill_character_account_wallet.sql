-- Ensure every registered character has a wallet row (zero values allowed).
INSERT INTO character_account_wallet (charId, account_name, char_name, emerge_coin, vip_expiration, vip_points)
SELECT c.charId, c.account_name, c.char_name, 0, 0, 0
FROM characters c
ON DUPLICATE KEY UPDATE
  account_name = VALUES(account_name),
  char_name = VALUES(char_name);
