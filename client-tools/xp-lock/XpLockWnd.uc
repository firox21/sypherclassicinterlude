// The lock next to the XP bar. Closed: the character gets no XP and no SP.
// It uses the server's .expoff and .expon chat commands.
class XpLockWnd extends UICommonAPI;

const TIMER_START = 30141;
const START_DELAY = 1000;
const INI_SECTION = "XpLockWnd";
const INI_FILE = "WindowsInfo.ini";
// From the left edge of the screen and from the bottom: right after the letters XP.
const POS_X = 228;
const POS_FROM_BOTTOM = 14;

var WindowHandle Me;
var string sPlayer;
var int nLocked;

function OnRegisterEvent()
{
	RegisterEvent(EV_GameStart);
	RegisterEvent(EV_Restart);
	RegisterEvent(EV_ResolutionChanged);
}

function OnLoad()
{
	Me = GetWindowHandle("XpLockWnd");
	Me.HideWindow();
}

function OnEvent(int Event_ID, string param)
{
	switch (Event_ID)
	{
		case EV_GameStart:
			sPlayer = "";
			Me.SetTimer(TIMER_START, START_DELAY);
			break;
		case EV_Restart:
			sPlayer = "";
			Me.KillTimer(TIMER_START);
			Me.HideWindow();
			break;
		case EV_ResolutionChanged:
			if (sPlayer != "")
			{
				Place();
			}
			break;
	}
}

function OnTimer(int TimerID)
{
	local UserInfo info;
	local int nSaved;

	if (TimerID != TIMER_START || GetGameStateName() != "GAMINGSTATE")
	{
		return;
	}
	if (GetPlayerInfo(info) == false)
	{
		return;
	}
	if (info.Name == "")
	{
		return;
	}
	Me.KillTimer(TIMER_START);
	sPlayer = info.Name;
	nLocked = 0;
	// A character that never used the button is left as the server has it.
	if (GetINIInt(INI_SECTION, sPlayer, nSaved, INI_FILE))
	{
		nLocked = nSaved;
		Send();
	}
	Me.ShowWindow();
	Place();
	Refresh();
}

function Place()
{
	local int nScreenWidth;
	local int nScreenHeight;

	GetCurrentResolution(nScreenWidth, nScreenHeight);
	Me.ClearAnchor();
	Me.MoveTo(POS_X, nScreenHeight - POS_FROM_BOTTOM);
	Me.BringToFront();
}

function Send()
{
	if (nLocked == 1)
	{
		ProcessChatMessage(".expoff", 0);
	}
	else
	{
		ProcessChatMessage(".expon", 0);
	}
}

function Refresh()
{
	GetButtonHandle("XpLockWnd.XpOpenBtn").SetTooltipText("XP and SP on. Click to stop them");
	GetButtonHandle("XpLockWnd.XpLockedBtn").SetTooltipText("XP locked: no XP and no SP. Click to unlock.");
	if (nLocked == 1)
	{
		GetButtonHandle("XpLockWnd.XpOpenBtn").HideWindow();
		GetButtonHandle("XpLockWnd.XpLockedBtn").ShowWindow();
	}
	else
	{
		GetButtonHandle("XpLockWnd.XpLockedBtn").HideWindow();
		GetButtonHandle("XpLockWnd.XpOpenBtn").ShowWindow();
	}
}

function OnClickButton(string strID)
{
	if (sPlayer == "")
	{
		return;
	}
	if (strID == "XpOpenBtn")
	{
		nLocked = 1;
	}
	else if (strID == "XpLockedBtn")
	{
		nLocked = 0;
	}
	else
	{
		return;
	}
	SetINIInt(INI_SECTION, sPlayer, nLocked, INI_FILE);
	Send();
	Refresh();
}
