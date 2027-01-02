// Auto potions row above the shortcut bar, with its settings window.
// Slot 1 = CP, slot 2 = HP, slot 3 = MP. The server uses the potions, this window
// only shows them and sends the settings with the "autopotion" bypass.
// The item ids and their order match dist/game/config/Custom/AutoPotions.ini.
class AutoPotionWnd extends UICommonAPI;

const TIMER_REFRESH = 30121;
const TIMER_SEND = 30122;
const REFRESH_DELAY = 1000;
const SEND_DELAY = 700;
const RESEND_TICKS = 30;
const INI_SECTION = "AutoPotionWnd";
const INI_FILE = "WindowsInfo.ini";

var WindowHandle Me;
var WindowHandle ConfigWnd;
var int nPercent[4];
var int nUse[4];
var int nTick;
var bool bReady;
var string sPlayer;
var string sAnchor;
var string sSlot1;
var string sSlot2;
var string sSlot3;

function OnRegisterEvent()
{
	RegisterEvent(EV_GameStart);
	RegisterEvent(EV_Restart);
}

function OnLoad()
{
	Me = GetWindowHandle("AutoPotionWnd");
	ConfigWnd = GetWindowHandle("AutoPotionWnd.AutoPotionConfigWnd");
	GetTextBoxHandle("AutoPotionWnd.AutoPotionConfigWnd.PotionTitle").SetText("Potion usage configuration");
	GetTextBoxHandle("AutoPotionWnd.AutoPotionConfigWnd.PotionLabel1").SetText("CP Potions:");
	GetTextBoxHandle("AutoPotionWnd.AutoPotionConfigWnd.PotionLabel2").SetText("HP Potions:");
	GetTextBoxHandle("AutoPotionWnd.AutoPotionConfigWnd.PotionLabel3").SetText("MP Potions:");
	GetButtonHandle("AutoPotionWnd.AutoPotionConfigWnd.PotionOkButton").SetNameText("OK");
	GetButtonHandle("AutoPotionWnd.PotionConfigButton").SetTooltipText("Configure potion usage");
	StopPotions();
}

function OnEvent(int Event_ID, string param)
{
	switch (Event_ID)
	{
		case EV_GameStart:
			StartPotions();
			break;
		case EV_Restart:
			StopPotions();
			break;
	}
}

function StartPotions()
{
	bReady = false;
	sAnchor = "";
	Me.KillTimer(TIMER_REFRESH);
	Me.SetTimer(TIMER_REFRESH, REFRESH_DELAY);
}

function StopPotions()
{
	bReady = false;
	Me.KillTimer(TIMER_REFRESH);
	Me.KillTimer(TIMER_SEND);
	ConfigWnd.HideWindow();
	Me.HideWindow();
}

function OnTimer(int TimerID)
{
	if (TimerID == TIMER_SEND)
	{
		Me.KillTimer(TIMER_SEND);
		SaveSettings();
		SendSettings();
	}
	else if (TimerID == TIMER_REFRESH)
	{
		RefreshPotions();
	}
}

function RefreshPotions()
{
	local UserInfo info;

	if (GetGameStateName() != "GAMINGSTATE")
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
		LoadSettings();
		bReady = true;
		nTick = 0;
		sSlot1 = "";
		sSlot2 = "";
		sSlot3 = "";
		Me.ShowWindow();
		ConfigWnd.HideWindow();
		SendSettings();
	}

	MoveToBar();
	RefreshSlot(1);
	RefreshSlot(2);
	RefreshSlot(3);

	// Sent again now and then, in case the server was busy and skipped it.
	nTick = nTick + 1;
	if (nTick >= RESEND_TICKS)
	{
		nTick = 0;
		SendSettings();
	}
}

function MoveToBar()
{
	local ShortcutWnd bar;
	local string sBar;

	bar = ShortcutWnd(GetScript("ShortcutWnd"));
	if (bar.IsVertical())
	{
		sBar = "ShortcutWnd.ShortcutWndVertical";
	}
	else
	{
		sBar = "ShortcutWnd.ShortcutWndHorizontal";
	}
	if (bar.getExpandNum() > 0)
	{
		sBar = sBar $ "_" $ String(bar.getExpandNum());
	}

	if (sBar == sAnchor)
	{
		return;
	}
	sAnchor = sBar;
	Me.ClearAnchor();
	if (bar.IsVertical())
	{
		Me.SetAnchor(sBar, "BottomLeft", "BottomRight", -1, -4);
	}
	else
	{
		Me.SetAnchor(sBar, "TopRight", "BottomRight", -6, -1);
	}
}

function int GetPotionID(int nType, int nIndex)
{
	switch (nType * 10 + nIndex)
	{
		case 10:
			return 55019;
		case 11:
			return 5592;
		case 12:
			return 5591;
		case 20:
			return 1540;
		case 21:
			return 55018;
		case 22:
			return 1539;
		case 23:
			return 1061;
		case 24:
			return 1060;
		case 25:
			return 1073;
		case 30:
			return 90310;
		case 31:
			return 90415;
		case 32:
			return 55017;
		case 33:
			return 728;
	}
	return 0;
}

function RefreshSlot(int nType)
{
	local array<ItemInfo> infoArray;
	local ItemInfo info;
	local ItemWindowHandle slot;
	local string sState;
	local int i;
	local bool bFound;

	for (i = 0; i < 6; i++)
	{
		if (bFound == false && GetPotionID(nType, i) > 0)
		{
			infoArray.Length = 0;
			if (class'UIDATA_INVENTORY'.static.FindItemByClassID(GetPotionID(nType, i), infoArray) > 0)
			{
				info = infoArray[0];
				bFound = true;
			}
		}
	}

	if (bFound)
	{
		sState = String(info.ID.ClassID) $ "_" $ String(info.ItemNum) $ "_" $ String(nUse[nType]);
	}
	else
	{
		sState = "none";
	}
	if (sState == GetSlotState(nType))
	{
		return;
	}
	SetSlotState(nType, sState);

	slot = GetItemWindowHandle("AutoPotionWnd.PotionSlot" $ String(nType));
	slot.Clear();
	ShowCounter(nType, 0, "");
	if (bFound)
	{
		info.IsToggle = nUse[nType] == 1;
		slot.AddItem(info);
		if (info.ItemNum > 99)
		{
			ShowCounter(nType, 3, "99+");
		}
		else
		{
			sState = String(info.ItemNum);
			ShowCounter(nType, Len(sState), sState);
		}
	}
}

function string GetSlotState(int nType)
{
	switch (nType)
	{
		case 1:
			return sSlot1;
		case 2:
			return sSlot2;
	}
	return sSlot3;
}

function SetSlotState(int nType, string sState)
{
	switch (nType)
	{
		case 1:
			sSlot1 = sState;
			break;
		case 2:
			sSlot2 = sState;
			break;
		case 3:
			sSlot3 = sState;
			break;
	}
}

function ShowCounter(int nType, int nDigits, string sCount)
{
	local string sPath;
	local string sTexture;

	sPath = "AutoPotionWnd.PotionCount" $ String(nType) $ "_";
	sTexture = "l2UI_CT1.AutoShotItemWnd.ItemCountNum_";
	GetTextureHandle(sPath $ "1").HideWindow();
	GetTextureHandle(sPath $ "2").HideWindow();
	GetTextureHandle(sPath $ "3").HideWindow();
	if (nDigits > 0)
	{
		if (nDigits == 3)
		{
			GetTextureHandle(sPath $ "1").SetTexture(sTexture $ "Plus");
		}
		else
		{
			GetTextureHandle(sPath $ "1").SetTexture(sTexture $ Right(sCount, 1));
		}
		GetTextureHandle(sPath $ "1").ShowWindow();
	}
	if (nDigits > 1)
	{
		GetTextureHandle(sPath $ "2").SetTexture(sTexture $ Mid(sCount, nDigits - 2, 1));
		GetTextureHandle(sPath $ "2").ShowWindow();
	}
	if (nDigits > 2)
	{
		GetTextureHandle(sPath $ "3").SetTexture(sTexture $ Left(sCount, 1));
		GetTextureHandle(sPath $ "3").ShowWindow();
	}
}

function OnRClickItem(string strID, int index)
{
	local int nType;

	if (Left(strID, 10) != "PotionSlot")
	{
		return;
	}
	nType = int(Right(strID, 1));
	if (nType < 1 || nType > 3)
	{
		return;
	}
	if (nUse[nType] == 1)
	{
		nUse[nType] = 0;
	}
	else
	{
		nUse[nType] = 1;
	}
	RefreshSlot(nType);
	SendLater();
}

function OnClickButton(string strID)
{
	switch (strID)
	{
		case "PotionConfigButton":
			if (ConfigWnd.IsShowWindow())
			{
				ConfigWnd.HideWindow();
			}
			else
			{
				ShowPercents();
				ConfigWnd.ShowWindow();
			}
			break;
		case "PotionOkButton":
			nPercent[1] = GetSliderCtrlHandle("AutoPotionWnd.AutoPotionConfigWnd.PotionSlider1").GetCurrentTick();
			nPercent[2] = GetSliderCtrlHandle("AutoPotionWnd.AutoPotionConfigWnd.PotionSlider2").GetCurrentTick();
			nPercent[3] = GetSliderCtrlHandle("AutoPotionWnd.AutoPotionConfigWnd.PotionSlider3").GetCurrentTick();
			ConfigWnd.HideWindow();
			SaveSettings();
			SendSettings();
			break;
	}
}

function OnModifyCurrentTickSliderCtrl(string strID, int iCurrentTick)
{
	local int nType;

	if (bReady == false || Left(strID, 12) != "PotionSlider")
	{
		return;
	}
	nType = int(Right(strID, 1));
	if (nType < 1 || nType > 3)
	{
		return;
	}
	if (iCurrentTick > 100)
	{
		iCurrentTick = 100;
	}
	GetTextBoxHandle("AutoPotionWnd.AutoPotionConfigWnd.PotionValue" $ String(nType)).SetText("< " $ String(iCurrentTick) $ "%");
}

function ShowPercents()
{
	local int i;

	for (i = 1; i < 4; i++)
	{
		GetSliderCtrlHandle("AutoPotionWnd.AutoPotionConfigWnd.PotionSlider" $ String(i)).SetCurrentTick(nPercent[i]);
		ShowPercent(i);
	}
}

function ShowPercent(int nType)
{
	GetTextBoxHandle("AutoPotionWnd.AutoPotionConfigWnd.PotionValue" $ String(nType)).SetText("< " $ String(nPercent[nType]) $ "%");
}

function LoadSettings()
{
	local int i;
	local int nValue;

	for (i = 1; i < 4; i++)
	{
		nPercent[i] = 70;
		nUse[i] = 0;
		if (GetINIInt(INI_SECTION, sPlayer $ "_percent" $ String(i), nValue, INI_FILE))
		{
			if (nValue >= 0 && nValue <= 100)
			{
				nPercent[i] = nValue;
			}
		}
		if (GetINIInt(INI_SECTION, sPlayer $ "_use" $ String(i), nValue, INI_FILE))
		{
			if (nValue == 1)
			{
				nUse[i] = 1;
			}
		}
	}
}

function SaveSettings()
{
	local int i;

	for (i = 1; i < 4; i++)
	{
		SetINIInt(INI_SECTION, sPlayer $ "_percent" $ String(i), nPercent[i], INI_FILE);
		SetINIInt(INI_SECTION, sPlayer $ "_use" $ String(i), nUse[i], INI_FILE);
	}
}

function SendLater()
{
	Me.KillTimer(TIMER_SEND);
	Me.SetTimer(TIMER_SEND, SEND_DELAY);
}

function SendSettings()
{
	RequestBypassToServer("autopotion cp " $ String(nPercent[1] * nUse[1]) $ " hp " $ String(nPercent[2] * nUse[2]) $ " mp " $ String(nPercent[3] * nUse[3]));
}
