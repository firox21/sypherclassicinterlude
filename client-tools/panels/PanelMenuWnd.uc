// Menu of the extra panels (the small button at the left end of the shortcut bar).
// It also runs the panels: it starts and stops them with the character, saves where they
// stand, and has the functions that all of them use.
class PanelMenuWnd extends UICommonAPI;

const TIMER_TICK = 30131;
const TICK_DELAY = 500;
const INI_SECTION = "PanelWnd";
const INI_FILE = "WindowsInfo.ini";
const MENU_WIDTH = 160;
const MENU_HEIGHT = 128;

var WindowHandle Me;
var bool bReady;
var string sPlayer;
var int nTick;
var int nShow[4];
var int nLock[4];
var int nLastX[4];
var int nLastY[4];

function OnRegisterEvent()
{
	RegisterEvent(EV_GameStart);
	RegisterEvent(EV_Restart);
}

function OnLoad()
{
	Me = GetWindowHandle("PanelMenuWnd");
	GetTextBoxHandle("PanelMenuWnd.PanelMenuTitle").SetText("Shortcut Options");
	GetButtonHandle("PanelMenuWnd.PanelMenuOk").SetNameText("OK");
	// Do not touch the other panels here. This runs while the client is still creating its windows.
	Me.HideWindow();
}

function OnEvent(int Event_ID, string param)
{
	switch (Event_ID)
	{
		case EV_GameStart:
			StopPanels();
			Me.SetTimer(TIMER_TICK, TICK_DELAY);
			break;
		case EV_Restart:
			StopPanels();
			break;
	}
}

function StopPanels()
{
	local int i;

	bReady = false;
	ExtraPanelWnd(GetScript("ExtraPanelWnd")).EndGuard();
	Me.KillTimer(TIMER_TICK);
	Me.HideWindow();
	for (i = 1; i < 4; i++)
	{
		GetWindowHandle(GetPanelName(i)).HideWindow();
	}
}

function OnTimer(int TimerID)
{
	local UserInfo info;
	local int i;

	if (TimerID != TIMER_TICK || GetGameStateName() != "GAMINGSTATE")
	{
		return;
	}

	if (bReady == false)
	{
		if (GetPlayerInfo(info) == false)
		{
			return;
		}
		if (info.Name == "")
		{
			return;
		}
		sPlayer = info.Name;
		nTick = 0;
		GetButtonHandle("ShortcutWnd.ShortcutWndHorizontal.PanelMenuBtn").SetTooltipText("Shortcut Options");
		GetButtonHandle("ShortcutWnd.ShortcutWndVertical.PanelMenuBtn").SetTooltipText("Shortcut Options");
		SetLibraryWnd(GetScript("SetLibraryWnd")).LoadPanel();
		ItemSkillWnd(GetScript("ItemSkillWnd")).LoadPanel();
		ExtraPanelWnd(GetScript("ExtraPanelWnd")).LoadPanel();
		for (i = 1; i < 4; i++)
		{
			nShow[i] = ReadInt("show" $ String(i), 0);
			nLock[i] = ReadInt("lock" $ String(i), 0);
			PlacePanel(i);
			RefreshLock(i);
		}
		bReady = true;
		ShowPanels();
	}

	nTick = nTick + 1;
	if (nShow[1] == 1)
	{
		SetLibraryWnd(GetScript("SetLibraryWnd")).RefreshSlots();
	}
	if (nShow[2] == 1)
	{
		ItemSkillWnd(GetScript("ItemSkillWnd")).RefreshSlots();
	}
	// The shortcuts arrive from the server around the start of the game.
	if (nShow[3] == 1 && nTick < 10)
	{
		ExtraPanelWnd(GetScript("ExtraPanelWnd")).RefreshSlots();
	}
	SavePositions();
}

function string GetPanelName(int nPanel)
{
	switch (nPanel)
	{
		case 1:
			return "SetLibraryWnd";
		case 2:
			return "ItemSkillWnd";
	}
	return "ExtraPanelWnd";
}

// The shortcuts were sent again, for example after a class change.
function RefreshShortcuts()
{
	nTick = 0;
}

// ---- Menu

function ToggleMenu()
{
	local Rect bar;
	local int i;

	if (Me.IsShowWindow())
	{
		Me.HideWindow();
		return;
	}
	if (bReady == false)
	{
		// The start of the game was missed, so load the panels now.
		Me.SetTimer(TIMER_TICK, TICK_DELAY);
		OnTimer(TIMER_TICK);
	}
	if (bReady == false)
	{
		return;
	}
	for (i = 1; i < 4; i++)
	{
		GetCheckBoxHandle("PanelMenuWnd.PanelCheck" $ String(i)).SetCheck(nShow[i] == 1);
	}

	bar = GetBarRect();
	Me.ShowWindow();
	Me.ClearAnchor();
	Me.SetDraggable(true);
	if (IsBarVertical())
	{
		MoveInside(Me, bar.nX - MENU_WIDTH - 2, bar.nY, MENU_WIDTH, MENU_HEIGHT);
	}
	else
	{
		MoveInside(Me, bar.nX, bar.nY - MENU_HEIGHT - 2, MENU_WIDTH, MENU_HEIGHT);
	}
	Me.BringToFront();
}

function OnClickButton(string strID)
{
	local int i;

	if (strID != "PanelMenuOk")
	{
		return;
	}
	Me.HideWindow();
	for (i = 1; i < 4; i++)
	{
		if (GetCheckBoxHandle("PanelMenuWnd.PanelCheck" $ String(i)).IsChecked())
		{
			nShow[i] = 1;
		}
		else
		{
			nShow[i] = 0;
		}
		WriteInt("show" $ String(i), nShow[i]);
	}
	ShowPanels();
}

function ShowPanels()
{
	if (nShow[1] == 1)
	{
		SetLibraryWnd(GetScript("SetLibraryWnd")).ShowPanel();
	}
	else
	{
		GetWindowHandle("SetLibraryWnd").HideWindow();
	}
	if (nShow[2] == 1)
	{
		ItemSkillWnd(GetScript("ItemSkillWnd")).ShowPanel();
	}
	else
	{
		GetWindowHandle("ItemSkillWnd").HideWindow();
	}
	if (nShow[3] == 1)
	{
		ExtraPanelWnd(GetScript("ExtraPanelWnd")).ShowPanel();
	}
	else
	{
		GetWindowHandle("ExtraPanelWnd").HideWindow();
	}
}

// ---- Lock
// Nothing can be dragged out of a locked panel or put into it, like the lock of the shortcut bar.
// A click on a slot still works, and the panel can still be moved.

function string GetButtonPrefix(int nPanel)
{
	switch (nPanel)
	{
		case 1:
			return "SetLibraryWnd.Set";
		case 2:
			return "ItemSkillWnd.Skill";
	}
	return "ExtraPanelWnd.Extra";
}

function bool IsLocked(int nPanel)
{
	return nLock[nPanel] == 1;
}

function SetLock(int nPanel, bool bLock)
{
	nLock[nPanel] = 0;
	if (bLock)
	{
		nLock[nPanel] = 1;
	}
	WriteInt("lock" $ String(nPanel), nLock[nPanel]);
	RefreshLock(nPanel);
}

function RefreshLock(int nPanel)
{
	local string sPrefix;

	sPrefix = GetButtonPrefix(nPanel);
	GetButtonHandle(sPrefix $ "LockedBtn").SetTooltipText("Unlock");
	GetButtonHandle(sPrefix $ "UnlockedBtn").SetTooltipText("Lock");
	if (nLock[nPanel] == 1)
	{
		GetButtonHandle(sPrefix $ "UnlockedBtn").HideWindow();
		GetButtonHandle(sPrefix $ "LockedBtn").ShowWindow();
	}
	else
	{
		GetButtonHandle(sPrefix $ "LockedBtn").HideWindow();
		GetButtonHandle(sPrefix $ "UnlockedBtn").ShowWindow();
	}
}

// ---- Positions

function bool IsBarVertical()
{
	local ShortcutWnd bar;

	bar = ShortcutWnd(GetScript("ShortcutWnd"));
	return bar.IsVertical();
}

function Rect GetBarRect()
{
	if (IsBarVertical())
	{
		return GetWindowHandle("ShortcutWnd.ShortcutWndVertical").GetRect();
	}
	return GetWindowHandle("ShortcutWnd.ShortcutWndHorizontal").GetRect();
}

// The upper edge of the highest row that is open. The potions and soulshots stand right above it.
function int GetBarTop()
{
	local WindowHandle row;
	local Rect rowRect;
	local int nTop;
	local int i;

	rowRect = GetBarRect();
	nTop = rowRect.nY;
	for (i = 1; i < 5; i++)
	{
		row = GetWindowHandle("ShortcutWnd.ShortcutWndHorizontal_" $ String(i));
		if (row.IsShowWindow())
		{
			rowRect = row.GetRect();
			if (rowRect.nY < nTop)
			{
				nTop = rowRect.nY;
			}
		}
	}
	return nTop;
}

// Moves a window, but never out of the screen.
function MoveInside(WindowHandle win, int nX, int nY, int nWidth, int nHeight)
{
	local int nScreenWidth;
	local int nScreenHeight;

	GetCurrentResolution(nScreenWidth, nScreenHeight);
	if (nX > nScreenWidth - nWidth)
	{
		nX = nScreenWidth - nWidth;
	}
	if (nY > nScreenHeight - nHeight)
	{
		nY = nScreenHeight - nHeight;
	}
	if (nX < 0)
	{
		nX = 0;
	}
	if (nY < 0)
	{
		nY = 0;
	}
	win.MoveTo(nX, nY);
}

function PlacePanel(int nPanel)
{
	local WindowHandle win;
	local Rect bar;
	local Rect size;
	local int nX;
	local int nY;

	win = GetWindowHandle(GetPanelName(nPanel));
	size = win.GetRect();
	nX = ReadInt("x" $ String(nPanel), -1);
	nY = ReadInt("y" $ String(nPanel), -1);
	if (nX < 0 || nY < 0)
	{
		// First time: around the shortcut bar.
		bar = GetBarRect();
		if (IsBarVertical())
		{
			nX = bar.nX - size.nWidth - 6;
			nY = bar.nY + 60 * nPanel;
		}
		else if (nPanel == 1)
		{
			nX = bar.nX + 162;
			nY = GetBarTop() - size.nHeight - 34;
		}
		else if (nPanel == 2)
		{
			nX = bar.nX - size.nWidth - 6;
			nY = bar.nY + bar.nHeight - size.nHeight;
		}
		else
		{
			nX = bar.nX + bar.nWidth + 6;
			nY = bar.nY + bar.nHeight - size.nHeight;
		}
	}
	win.ClearAnchor();
	win.SetDraggable(true);
	MoveInside(win, nX, nY, size.nWidth, size.nHeight);
	size = win.GetRect();
	nLastX[nPanel] = size.nX;
	nLastY[nPanel] = size.nY;
}

function SavePositions()
{
	local Rect size;
	local int i;

	for (i = 1; i < 4; i++)
	{
		if (nShow[i] == 1)
		{
			size = GetWindowHandle(GetPanelName(i)).GetRect();
			if (size.nX != nLastX[i] || size.nY != nLastY[i])
			{
				nLastX[i] = size.nX;
				nLastY[i] = size.nY;
				WriteInt("x" $ String(i), size.nX);
				WriteInt("y" $ String(i), size.nY);
			}
		}
	}
}

// Puts a small window of a panel above the panel, or below it when there is no room.
function PlacePopup(string sPanel, string sPopup, int nX, int nWidth, int nHeight)
{
	local WindowHandle popup;
	local Rect size;
	local int nY;
	local int nScreenWidth;
	local int nScreenHeight;

	popup = GetWindowHandle(sPanel $ "." $ sPopup);
	if (popup.IsShowWindow())
	{
		// Leave it where it is, the player may have moved it.
		return;
	}
	GetCurrentResolution(nScreenWidth, nScreenHeight);
	size = GetWindowHandle(sPanel).GetRect();
	if (size.nX + nX + nWidth > nScreenWidth)
	{
		nX = nScreenWidth - nWidth - size.nX;
	}
	if (size.nX + nX < 0)
	{
		nX = 0 - size.nX;
	}
	nX = size.nX + nX;
	nY = size.nY - nHeight - 2;
	if (nY < 0)
	{
		nY = size.nY + size.nHeight + 2;
	}
	popup.ShowWindow();
	popup.ClearAnchor();
	popup.SetDraggable(true);
	popup.MoveTo(nX, nY);
}

// ---- Settings of the character

function int ReadInt(string sKey, int nDefault)
{
	local int nValue;

	if (GetINIInt(INI_SECTION, sPlayer $ "_" $ sKey, nValue, INI_FILE))
	{
		return nValue;
	}
	return nDefault;
}

function WriteInt(string sKey, int nValue)
{
	SetINIInt(INI_SECTION, sPlayer $ "_" $ sKey, nValue, INI_FILE);
}

// ---- Items

function ItemInfo GetEmptyItem()
{
	local ItemInfo info;

	info.IconName = "L2ui_ct1.emptyBtn";
	// Without a number the client shows no tooltip for it and it cannot be dragged.
	info.ID = GetItemID(-1);
	return info;
}

// The client's IsEquipItem answers yes for items in the bag and no for items that are worn.
function bool IsWorn(int nObjectID)
{
	if (nObjectID <= 0)
	{
		return false;
	}
	if (class'UIDATA_INVENTORY'.static.HasItem(nObjectID) == false)
	{
		return false;
	}
	return class'UIDATA_INVENTORY'.static.IsEquipItem(nObjectID) == false;
}

// True when something was dragged out of a panel, so its slot has to be emptied. Dropping it
// on a panel or on the shortcut bar moves or copies it instead.
function bool IsDraggedOut(string sTarget)
{
	if (sTarget == "")
	{
		return false;
	}
	if (Left(sTarget, 3) == "Set" || Left(sTarget, 5) == "Skill" || Left(sTarget, 5) == "Extra" || Left(sTarget, 8) == "Shortcut")
	{
		return false;
	}
	return sTarget != "ItemSkillWnd";
}

// The item from the inventory. A saved item that is not there any more is shown dark.
function ItemInfo GetSavedItem(int nObjectID, int nClassID)
{
	local ItemInfo info;

	if (nObjectID <= 0)
	{
		return GetEmptyItem();
	}
	if (class'UIDATA_INVENTORY'.static.FindItem(nObjectID, info))
	{
		// The enchant level on the icon, as in the inventory.
		if (info.Enchanted > 0 && info.Enchanted <= 255)
		{
			info.ForeTexture = "SypherEnchant.e" $ String(info.Enchanted);
		}
		return info;
	}
	class'UIDATA_ITEM'.static.GetItemInfo(GetItemID(nClassID), info);
	info.bDisabled = 1;
	return info;
}

// Enough to see if a slot has to be drawn again.
function string GetItemState(int nObjectID)
{
	local ItemInfo info;

	if (nObjectID <= 0)
	{
		return "-";
	}
	if (class'UIDATA_INVENTORY'.static.FindItem(nObjectID, info))
	{
		if (IsWorn(nObjectID))
		{
			return String(nObjectID) $ "w" $ String(info.Enchanted);
		}
		return String(nObjectID) $ "+" $ String(info.Enchanted);
	}
	return String(nObjectID) $ "x";
}

function SetSlotItem(string sSlot, ItemInfo info)
{
	local ItemWindowHandle slot;

	slot = GetItemWindowHandle(sSlot);
	slot.Clear();
	slot.AddItem(info);
}
