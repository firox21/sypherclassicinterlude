# Run the game client under Wine, up to the login screen

For testing Interface.u and Interface.xdat before they go to the user. `t.sh <name> <Interface.u> <Interface.xdat> [seconds]`
starts the client and saves a screenshot to /tmp/r_<name>.png; crashwhite=1 means the crash window is showing.
Never press "Submit Bug Report" in it.

- Needs wine (32 bit), xvfb, xdotool, imagemagick and the i386 packages libgl1, libgl1-mesa-dri, libglx-mesa0.
- TMPDIR, TEMP and TMP must be unset, or the client stops with "free(): invalid pointer".
- Client copy in /tmp/cl, staged from the user's PC: system/, Maps/{Entry,SkyLevel}.unr, SysTextures/{Icon,L2UI,L2UI_CH3,
  L2UI_CT1,L2Font-eu,L2Sypher,Sypher*,Sek,Default,UWindowFonts}.utx, StaticMeshes/{L2_Lobby,L2Sky_S}.usx,
  Textures/L2_Lobby_T.utx, ui*.ugx, sp_*.bmp.
- Copy Entry.unr over Maps/Lobby01.unr and Maps/Lobby01_Classic.unr: the real lobby map runs out of memory.
- Text has height 0 here, which divides by zero in NCChatListBox. In the TEST COPY of NWindow.dll only, write
  b9 0c 00 00 00 90 at RVA 0x472e9b. Text stays invisible in the screenshots. Never give that file to anyone.
- Windows of GamingState are not created at login. In a test build, let their scripts register EV_ShortcutPageUpdate (640):
  the client fires it at startup and then creates them. A timer can then show them for a screenshot.
- 2026-12-30: ready-made test build for the Skills window: skill-enchant/build_test.py (opens MagicSkillWnd and the drawer 5 s after start).
