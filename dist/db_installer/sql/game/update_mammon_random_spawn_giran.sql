-- Remove Mammon from random_spawn (weekday Giran Mammon: MammonGiranWeekdaySpawns in core).
DELETE FROM `random_spawn` WHERE `groupId` IN (11, 12);
DELETE FROM `random_spawn_loc` WHERE `groupId` IN (11, 12);
