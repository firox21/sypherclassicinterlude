// Additional panel: a free grid of shortcuts for skills, items and macros.
// Its slots are the client's own shortcuts of pages 18 to 20, which the shortcut bar leaves out
// (MAX_Page in ShortcutWnd), so the server saves them like all the others.
// ShortcutWnd passes on the shortcut events.
class ExtraPanelWnd extends UICommonAPI;

const MAX_SLOTS = 36;
const MAX_COLS = 12;
const MAX_ROWS = 3;
const FIRST_SHORTCUT = 204;
const TIMER_GUARD = 30132;

var WindowHandle Me;
var int nCols;
var int nRows;
var int nNewCols;
var int nNewRows;
var bool bGuard;
var bool bOver;

function OnLoad()
{
	Me = GetWindowHandle("ExtraPanelWnd");
	GetTextBoxHandle("ExtraPanelWnd.ExtraSizeWnd.ExtraWidthTitle").SetText("Width");
	GetTextBoxHandle("ExtraPanelWnd.ExtraSizeWnd.ExtraHeightTitle").SetText("Height");
	GetButtonHandle("ExtraPanelWnd.ExtraSizeWnd.ExtraSizeOk").SetNameText("OK");
	GetButtonHandle("ExtraPanelWnd.ExtraSizeBtn").SetTooltipText("Resize");
}

function PanelMenuWnd GetMenu()
{
	return PanelMenuWnd(GetScript("PanelMenuWnd"));
}

function LoadPanel()
{
	nCols = GetMenu().ReadInt("extracols", 5);
	nRows = GetMenu().ReadInt("extrarows", 2);
	if (nCols < 1 || nCols > MAX_COLS)
	{
		nCols = 5;
	}
	if (nRows < 1 || nRows > MAX_ROWS)
	{
		nRows = 2;
	}
	Resize();
}

function ShowPanel()
{
	Me.ShowWindow();
	GetWindowHandle("ExtraPanelWnd.ExtraSizeWnd").HideWindow();
	Resize();
}

function Resize()
{
	local int i;

	for (i = 0; i < MAX_SLOTS; i++)
	{
		if (i % MAX_COLS < nCols && i / MAX_COLS < nRows)
		{
			GetTextureHandle("ExtraPanelWnd.ExtraPanel" $ String(i)).ShowWindow();
			GetWindowHandle("ExtraPanelWnd.ExtraSlot" $ String(i)).ShowWindow();
		}
		else
		{
			GetTextureHandle("ExtraPanelWnd.ExtraPanel" $ String(i)).HideWindow();
			GetWindowHandle("ExtraPanelWnd.ExtraSlot" $ String(i)).HideWindow();
		}
	}
	Me.SetWindowSize(24 + nCols * 37, 9 + nRows * 37);
	RefreshSlots();
}

function RefreshSlot(int nSlot)
{
	class'UIAPI_SHORTCUTITEMWINDOW'.static.UpdateShortcut("ExtraPanelWnd.ExtraSlot" $ String(nSlot), FIRST_SHORTCUT + nSlot);
}

function RefreshSlots()
{
	local int i;

	for (i = 0; i < MAX_SLOTS; i++)
	{
		RefreshSlot(i);
	}
}

// ---- Lock
// The client has one lock for all shortcuts, the one of the shortcut bar. While the mouse is on
// this panel, and until the mouse button is released after it, the lock of the panel is used.

function OnMouseOver(WindowHandle a_WindowHandle)
{
	bOver = true;
	if (GetOptionBool("Game", "IsLockShortcutWnd") != GetMenu().IsLocked(3))
	{
		SetOptionBool("Game", "IsLockShortcutWnd", GetMenu().IsLocked(3));
	}
	if (bGuard == false)
	{
		bGuard = true;
		Me.SetTimer(TIMER_GUARD, 100);
	}
}

function OnMouseOut(WindowHandle a_WindowHandle)
{
	bOver = false;
}

function OnTimer(int TimerID)
{
	if (TimerID != TIMER_GUARD || bOver || IsKeyDown(IK_LeftMouse))
	{
		return;
	}
	EndGuard();
}

// Gives the lock back to the shortcut bar.
function EndGuard()
{
	local ShortcutWnd bar;

	if (bGuard == false)
	{
		return;
	}
	bGuard = false;
	bOver = false;
	Me.KillTimer(TIMER_GUARD);
	bar = ShortcutWnd(GetScript("ShortcutWnd"));
	SetOptionBool("Game", "IsLockShortcutWnd", bar.m_IsLocked);
}

// ---- Buttons

function OnClickButton(string strID)
{
	switch (strID)
	{
		case "ExtraUnlockedBtn":
			GetMenu().SetLock(3, true);
			SetOptionBool("Game", "IsLockShortcutWnd", true);
			break;
		case "ExtraLockedBtn":
			GetMenu().SetLock(3, false);
			SetOptionBool("Game", "IsLockShortcutWnd", false);
			break;
		case "ExtraSizeBtn":
			if (GetWindowHandle("ExtraPanelWnd.ExtraSizeWnd").IsShowWindow())
			{
				GetWindowHandle("ExtraPanelWnd.ExtraSizeWnd").HideWindow();
			}
			else
			{
				nNewCols = nCols;
				nNewRows = nRows;
				GetMenu().PlacePopup("ExtraPanelWnd", "ExtraSizeWnd", 0, 200, 108);
				GetSliderCtrlHandle("ExtraPanelWnd.ExtraSizeWnd.ExtraWidthSlider").SetCurrentTick(nCols - 1);
				GetSliderCtrlHandle("ExtraPanelWnd.ExtraSizeWnd.ExtraHeightSlider").SetCurrentTick(nRows - 1);
				ShowNewSize();
			}
			break;
		case "ExtraSizeOk":
			GetWindowHandle("ExtraPanelWnd.ExtraSizeWnd").HideWindow();
			nCols = nNewCols;
			nRows = nNewRows;
			GetMenu().WriteInt("extracols", nCols);
			GetMenu().WriteInt("extrarows", nRows);
			Resize();
			break;
	}
}

function OnModifyCurrentTickSliderCtrl(string strID, int iCurrentTick)
{
	// The client also calls this while it creates the slider. The panel does not exist yet then,
	// and asking for one of its parts would make the client create it a second time and crash.
	if (nNewCols == 0)
	{
		return;
	}
	if (iCurrentTick < 0)
	{
		return;
	}
	if (strID == "ExtraWidthSlider" && iCurrentTick < MAX_COLS)
	{
		nNewCols = iCurrentTick + 1;
		ShowNewSize();
	}
	else if (strID == "ExtraHeightSlider" && iCurrentTick < MAX_ROWS)
	{
		nNewRows = iCurrentTick + 1;
		ShowNewSize();
	}
}

function ShowNewSize()
{
	GetTextBoxHandle("ExtraPanelWnd.ExtraSizeWnd.ExtraWidthValue").SetText(String(nNewCols));
	GetTextBoxHandle("ExtraPanelWnd.ExtraSizeWnd.ExtraHeightValue").SetText(String(nNewRows));
}
