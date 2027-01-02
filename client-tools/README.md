# Client window tools (Interface.u and Interface.xdat)

Client: <your folder>\Classic_Interlude_Client_NA-110\system. Clean originals and the installed auto potions build are in ../auto-potions-client/auto-potions-client.zip (`original-backup/`, `system/`).

Scripts have hard-coded paths: `D` in upk.py (folder with Interface.u, NWindow.u, Core.u, Engine.u), the xdat path in xd.py, sys.path `/tmp`, and output `/tmp/client/out`. Change them for your setup. val.py and cons.py also need the script sources extracted to `/tmp/src/Interface/<Class>.uc` (use `P(f).text(i)` on each TextBuffer export named ScriptText).

## Files
- upk.py: package reader. upk_w.py: compact index writer.
- uc.py: small UnrealScript compiler (only the syntax these windows use).
- val.py: recompiles the client's own functions and compares bytes. cons.py: same, per language feature.
- build_u.py: compiles AutoPotionWnd.uc and appends it as a new class. ver_u.py: checks the result.
- xd.py: xdat dump. xp.py: finds the window count. build_x.py: builds the window from copies of existing records and inserts it.

## Interface.u
28 byte header `Lineage2Ver111`, the rest XOR 0xAC, UE2 package version 132 licensee 40. New bodies, then full name, import and export tables, are appended at the end and the header (offsets, counts, last generation) is updated. Existing bodies and offsets are not touched. Functions already declared in a parent need the parent function as `super`. The class CRCs in dependencies are 0. Only objects already in the import table can be used, otherwise add imports.

## Interface.xdat
Plain. Strings are length byte (including NUL) + text + NUL. Top-level window count is an int at offset 21708 (329 originally), windows start at 21712. The new window goes in before AutoShotItemWnd (offset 127309 in the original). A window header ends with its child count (int). Anchors are (own point, target point): 1 TopLeft, 3 TopRight, 7 BottomLeft, 8 BottomCenter, 9 BottomRight. In script, SetAnchor takes (target, target point, own point, x, y).

build_x.py expects the ORIGINAL xdat. On the auto potions build the count is 330 and offsets after 127309 are shifted by 9141.

## build_shop.py
Builds the Sypher Shop client files from the server's PrimeShop.xml. Run it on the original files (sypher-shop-client/original-backup), see sypher-shop-client/README.md.

## build_icons.py
Puts a yellow border and a small icon on the Dominator buffs in SysTextures/Icon.utx (Lineage2Ver121, one byte XOR). Run it on the original file (dominator-icons/original-backup). The skill and small icon pairs are in PAIRS.

## build_board.py
Community Board tabs (Drop Search, Raidboss Status, Rankings) and the L2Sypher button. Patches BoardWnd in both Interface files, replacing existing functions (new bodies appended, export table rewritten). Run it on files that still have the original BoardWnd; Core.u, Engine.u and NWindow.u must be in folder D too. Result: ../community-board/SypherTabs-client.rar.

## build_logos.py
Builds SysTextures/L2Sypher.utx (board logos) from ../community-board/logo-art. The client shows page images at real size and crops them to width/height, it never scales. A new package needs the Lineage2Ver121 header; its XOR key is the sum of the lower case file name characters & 255.

## build_item_icons.py
M on crafting materials, grade letters on parts (needs material_overlay.png beside it). Adds SysTextures/SypherIcons.utx and changes only the icon field in EtcItemgrp_Classic.dat plus new names at the end of L2GameDataName.dat. It can run on the current files: items that already have one of our pictures keep it, new pictures are added. build_shop.py starts from the original files, so run this on its result afterwards. Result: ../item-icons.

## server_item_icons.py
Writes the SypherIcons names from the built client files into the server item XMLs (Drop Search and other board pages read them): <repo> <built client folder>.

## build_enchant_icons.py
+1 to +255 on the icons of enchanted weapons, armors and jewels. Adds SysTextures/SypherEnchant.utx and patches ParamToItemInfo (UICommonAPI) and HandleEnchantResult (ItemEnchantWnd) in Interface.u, using the item's ForeTexture layer. Run it on the player's CURRENT Interface.u; any later Interface.u work must start from the result. Result: ../enchant-icons.

## build_armor_glow.py
Glow on full armor sets: silver +6, blue +8, gold +10. Changes FullArmorEnchantEffectData.dat (colors), Armorgrp_Classic.dat (effect type of the set items) and two bytes in Engine.dll (the client switches this glow off below R grade). Run it on files without the glow (armor-glow/original-backup): <repo> <client folder> <output>. Run it again when the armor sets on the server change. Result: ../armor-glow.

## Cloaks
Six craftable cloaks, their masterworks, recipes, Cloak Fragment and skills. All names and numbers are in cloaks_data.py.
- build_cloaks_server.py <repo>: data and Rates.ini. Run it once, on files without the cloaks.
- build_cloaks_client.py <client folder> <out>: nine item, skill and recipe files, L2GameDataName and SypherCloaks.utx. Run it once, on client files without the cloaks (the *.before-cloaks files).
- build_cloak_effects.py <client folder> <out>: skill animations. Writes SypherEffects.u (recolored copies of the client's own effects) and AbnormalDefaultEffect.dat. Can be run again at any time. Needs LineageEffect.u, LineageEffectsTextures(2).utx and LineageEffectsStaticmeshes.usx in the client folder. Colors: PURPLE, EMBER, GOLD, GREY; flames: flames().
- check_cloaks.py <client before> <out>: reads the built files back. Always run it.
Result: ../cloaks.

## build_shirt.py
Sypher Shirt (item 21580) and its blessed scroll (21582): chances, bonuses and texts in one place. `server <repo>` once, on data without the shirt; `client <client folder> <out>` on the player's current files, can be run again. The bonuses are options 30259-30276; the client shows its own text for them (optiondata_client_Classic-eu.dat). Result: ../sypher-shirt.

## Cloak update (skill icons, names)
`python3 -I build_cloak_update.py <client folder> <out>` after `build_cloaks_client.py`: icons of the five party skills from `cloak-skill-icons/*.dds` with a 2 pixel yellow edge, and no "Masterwork" in the cloak names. Start from the client's current files.

## panels/ (Set Library, Item Skill, Additional panel)
`panels/build_panels_x.py` (Interface.xdat) and `panels/build_panels_u.py` (Interface.u) add four windows and patch ShortcutWnd. Copy the tools to /tmp and `panels/` to /tmp/panels, set folder D in upk.py and the path in xd.py to the player's current client files. They must run on an Interface without the panels (item-panels/original-backup); to change the panels, build again from there, plus whatever was changed later.

## build_augment_icons.py
Own icons with a gold border and star badge for all weapon augmentation skills (3080-3259, every level). `python3 -I build_augment_icons.py <client folder> <out>` on the client's current files, can be run again. Needs augment_overlay.png beside it (border and badge measured from the user's pictures). Adds SysTextures/SypherAugment.utx, changes the icon in Skillgrp_Classic.dat and adds names to L2GameDataName.dat. Result: ../augment-icons.

## build_reuse_percent.py
Percent of the reuse time (%0 to %99) on every icon on cooldown. The client picks one of 360 darkening pictures in SysTextures/L2_SkillTime.utx by elapsed time; the script paints the percent into them in place. Run it on the original file (reuse-percent/original-backup). Result: ../reuse-percent.

## Next Target (patch_next_target.py, build_next_target.py)
`patch_next_target.py <system dir> <out>` patches unpatched Engine.dll and NWindow.dll (action 2000 = ranged 1400, 2001/2002 = Monster/PC toggle). Run Engine.dll on the current file (it has the armor glow patch). build_next_target.py makes the button, Ctrl+T and script. Result and originals: ../next-target.

## Auto macro (patch_auto_macro.py)
`python3 -I patch_auto_macro.py <NWindow.dll with the Next Target patch> <out dll>`: auto macro steps 0.2 s instead of 1 s, not stopped by moving, clicking, items, skills or chat, stops on death, flag or negative reputation, cannot be turned on in a peace zone (message), waits if carried into one, one per PC, reports start/stop to the server (PR 31). Adds section .sypauto. Any later NWindow.dll work must start from this output. Result and the file from before: ../auto-macro.

## build_item_counts.py
Count on stackable item icons (99+ above 99). Sets bShowCount in ParamToItemInfo (UICommonAPI) in Interface.u; the client draws the number itself. Run on the player's current Interface.u. Result: ../item-counts.

## patch_item_counts.py, build_count_font.py
Item counts in the bottom left, bold with a black outline. `patch_item_counts.py <NWindow.dll> <out>` on the current file (after auto macro) moves the number (inventory and shortcut bar) and points the client at SysTextures/SypherCount.utx, which `build_count_font.py <SysTextures folder>` writes. Any later NWindow.dll work must start from the patched file (../item-counts/install/system).

## patch_auto_potion_rclick.py
Right click to toggle potions, percentages saved with OK. Run once on the current Interface.u (see the file top).

## fix_mana_potion_icon.py
Picture for the Mana Potion buff (skill 26030) in Skillgrp_Classic.dat. Run on the current files. Result: ../potion-icons.

## xp-lock/ (lock on the XP bar)
Adds the window XpLockWnd: an open and a closed lock right of the letters XP. It sends the server's own `.expoff` and `.expon`, so the server needs no change. Run `xp-lock/build_xplock_u.py` and `xp-lock/build_xplock_x.py` on the player's current Interface.u and Interface.xdat (without the lock). The window count in Interface.xdat is now at offset 21730, not 21708. Result and originals: ../xp-lock.
