// Item Skill panel: one click equips a weapon, uses its skill and then equips the next weapon.
// The arrow turns the edit mode on and off. There a click on a slot opens its settings.
class ItemSkillWnd extends UICommonAPI;

const MAX_SLOTS = 12;
const MAX_COLS = 4;
const MAX_ROWS = 3;

var WindowHandle Me;
var int nCols;
var int nRows;
var int nNewCols;
var int nNewRows;
var int nEdit;
var bool bEdit;
var int nWeapon[12];
var int nWeaponClass[12];
var int nSkill[12];
var int nSkillLevel[12];
var int nSkillSub[12];
var int nNext[12];
var int nNextClass[12];
var array<string> aState;

function OnLoad()
{
	Me = GetWindowHandle("ItemSkillWnd");
	aState.Length = MAX_SLOTS;
	GetTextBoxHandle("ItemSkillWnd.SkillSizeWnd.SkillWidthTitle").SetText("Width");
	GetTextBoxHandle("ItemSkillWnd.SkillSizeWnd.SkillHeightTitle").SetText("Height");
	GetButtonHandle("ItemSkillWnd.SkillSizeWnd.SkillSizeOk").SetNameText("OK");
	GetTextBoxHandle("ItemSkillWnd.SkillSetWnd.SkillSetTitle").SetText("Settings");
	GetButtonHandle("ItemSkillWnd.SkillSetWnd.SkillSetClose").SetNameText("Close");
	GetButtonHandle("ItemSkillWnd.SkillSizeBtn").SetTooltipText("Resize");
	GetButtonHandle("ItemSkillWnd.SkillEditBtn").SetTooltipText("Edit item skills");
	GetButtonHandle("ItemSkillWnd.SkillDoneBtn").SetTooltipText("Close editing");
}

function PanelMenuWnd GetMenu()
{
	return PanelMenuWnd(GetScript("PanelMenuWnd"));
}

function LoadPanel()
{
	local int i;

	nCols = GetMenu().ReadInt("skillcols", 4);
	nRows = GetMenu().ReadInt("skillrows", 2);
	if (nCols < 1 || nCols > MAX_COLS)
	{
		nCols = 4;
	}
	if (nRows < 1 || nRows > MAX_ROWS)
	{
		nRows = 2;
	}
	for (i = 0; i < MAX_SLOTS; i++)
	{
		nWeapon[i] = GetMenu().ReadInt("weapon" $ String(i), 0);
		nWeaponClass[i] = GetMenu().ReadInt("weaponid" $ String(i), 0);
		nSkill[i] = GetMenu().ReadInt("skill" $ String(i), 0);
		nSkillLevel[i] = GetMenu().ReadInt("skilllevel" $ String(i), 0);
		nSkillSub[i] = GetMenu().ReadInt("skillsub" $ String(i), 0);
		nNext[i] = GetMenu().ReadInt("next" $ String(i), 0);
		nNextClass[i] = GetMenu().ReadInt("nextid" $ String(i), 0);
	}
	Resize();
}

function ShowPanel()
{
	Me.ShowWindow();
	GetWindowHandle("ItemSkillWnd.SkillSizeWnd").HideWindow();
	SetEdit(false);
	Resize();
}

function bool IsSlotShown(int nSlot)
{
	return nSlot % MAX_COLS < nCols && nSlot / MAX_COLS < nRows;
}

function Resize()
{
	local int i;

	for (i = 0; i < MAX_SLOTS; i++)
	{
		aState[i] = "";
		if (IsSlotShown(i))
		{
			GetTextureHandle("ItemSkillWnd.SkillPanel" $ String(i)).ShowWindow();
			GetItemWindowHandle("ItemSkillWnd.SkillSlot" $ String(i)).ShowWindow();
		}
		else
		{
			GetTextureHandle("ItemSkillWnd.SkillPanel" $ String(i)).HideWindow();
			GetItemWindowHandle("ItemSkillWnd.SkillSlot" $ String(i)).HideWindow();
		}
	}
	// Not less than 56, so the strip has a free spot to drag the panel by.
	Me.SetWindowSize(24 + nCols * 37, Max(9 + nRows * 37, 56));
	RefreshSlots();
}

// ---- Slots

function ItemInfo GetSkillItem(int nSlot)
{
	local ItemInfo info;

	if (nSkill[nSlot] <= 0)
	{
		return GetMenu().GetEmptyItem();
	}
	info.ID = GetItemID(nSkill[nSlot]);
	info.Level = nSkillLevel[nSlot];
	info.SubLevel = nSkillSub[nSlot];
	info.Name = class'UIDATA_SKILL'.static.GetName(info.ID, info.Level, info.SubLevel);
	info.IconName = class'UIDATA_SKILL'.static.GetIconName(info.ID, info.Level, info.SubLevel);
	info.Description = class'UIDATA_SKILL'.static.GetDescription(info.ID, info.Level, info.SubLevel);
	info.ItemSubType = 2;
	return info;
}

function RefreshSlots()
{
	local int i;
	local int nAlpha;
	local string sState;
	local ItemInfo info;

	for (i = 0; i < MAX_SLOTS; i++)
	{
		if (IsSlotShown(i))
		{
			sState = "s" $ String(nSkill[i]) $ "_" $ String(nSkillLevel[i]) $ "_" $ GetMenu().GetItemState(nWeapon[i]) $ "_" $ GetMenu().GetItemState(nNext[i]);
			if (sState != aState[i])
			{
				aState[i] = sState;
				if (nSkill[i] > 0)
				{
					info = GetSkillItem(i);
					// Dark while the weapon is not in the hand. A click still equips it.
					nAlpha = 255;
					if (class'UIDATA_INVENTORY'.static.HasItem(nWeapon[i]) == false)
					{
						info.bDisabled = 1;
					}
					else if (GetMenu().IsWorn(nWeapon[i]) == false)
					{
						nAlpha = 130;
					}
					GetItemWindowHandle("ItemSkillWnd.SkillSlot" $ String(i)).SetAlpha(nAlpha);
				}
				else
				{
					info = GetMenu().GetSavedItem(nWeapon[i], nWeaponClass[i]);
					GetItemWindowHandle("ItemSkillWnd.SkillSlot" $ String(i)).SetAlpha(255);
				}
				GetMenu().SetSlotItem("ItemSkillWnd.SkillSlot" $ String(i), info);
				if (bEdit && i == nEdit)
				{
					RefreshSettings();
				}
			}
		}
	}
}

function RefreshSettings()
{
	local ItemInfo info;
	local string sWnd;

	sWnd = "ItemSkillWnd.SkillSetWnd.";
	info = GetMenu().GetSavedItem(nWeapon[nEdit], nWeaponClass[nEdit]);
	GetMenu().SetSlotItem(sWnd $ "SkillPart0", info);
	if (nWeapon[nEdit] > 0)
	{
		GetTextBoxHandle(sWnd $ "SkillText0").SetText(info.Name);
	}
	else
	{
		GetTextBoxHandle(sWnd $ "SkillText0").SetText("Select the augmented weapon you want to equip.");
	}

	info = GetSkillItem(nEdit);
	GetMenu().SetSlotItem(sWnd $ "SkillPart1", info);
	if (nSkill[nEdit] > 0)
	{
		GetTextBoxHandle(sWnd $ "SkillText1").SetText(info.Name);
	}
	else
	{
		GetTextBoxHandle(sWnd $ "SkillText1").SetText("Select active skill you want to use.");
	}

	info = GetMenu().GetSavedItem(nNext[nEdit], nNextClass[nEdit]);
	GetMenu().SetSlotItem(sWnd $ "SkillPart2", info);
	if (nNext[nEdit] > 0)
	{
		GetTextBoxHandle(sWnd $ "SkillText2").SetText(info.Name);
	}
	else
	{
		GetTextBoxHandle(sWnd $ "SkillText2").SetText("(optional) Select weapon you want to equip after skill usage.");
	}
}

function SetEdit(bool bNewEdit)
{
	bEdit = bNewEdit;
	if (bEdit)
	{
		GetButtonHandle("ItemSkillWnd.SkillEditBtn").HideWindow();
		GetButtonHandle("ItemSkillWnd.SkillDoneBtn").ShowWindow();
		SelectSlot(0);
	}
	else
	{
		GetButtonHandle("ItemSkillWnd.SkillEditBtn").ShowWindow();
		GetButtonHandle("ItemSkillWnd.SkillDoneBtn").HideWindow();
		GetWindowHandle("ItemSkillWnd.SkillSetWnd").HideWindow();
		RefreshFrames();
	}
}

function SelectSlot(int nSlot)
{
	nEdit = nSlot;
	GetWindowHandle("ItemSkillWnd.SkillSizeWnd").HideWindow();
	RefreshFrames();
	GetMenu().PlacePopup("ItemSkillWnd", "SkillSetWnd", 0, 390, 190);
	RefreshSettings();
}

// A light frame around the slot that is being edited.
function RefreshFrames()
{
	local int i;

	for (i = 0; i < MAX_SLOTS; i++)
	{
		if (bEdit && i == nEdit)
		{
			GetTextureHandle("ItemSkillWnd.SkillFrame" $ String(i)).ShowWindow();
		}
		else
		{
			GetTextureHandle("ItemSkillWnd.SkillFrame" $ String(i)).HideWindow();
		}
	}
}

function int GetSlotNumber(string strID, string sPrefix)
{
	if (Left(strID, Len(sPrefix)) != sPrefix)
	{
		return -1;
	}
	return int(Mid(strID, Len(sPrefix)));
}

function OnClickItem(string strID, int index)
{
	local int nSlot;

	nSlot = GetSlotNumber(strID, "SkillSlot");
	if (nSlot < 0)
	{
		return;
	}
	if (bEdit)
	{
		SelectSlot(nSlot);
	}
	else if (nWeapon[nSlot] > 0 && nSkill[nSlot] > 0)
	{
		RequestBypassToServer("panel skill " $ String(nWeapon[nSlot]) $ " " $ String(nSkill[nSlot]) $ " " $ String(nNext[nSlot]));
	}
	else if (nWeapon[nSlot] > 0 || nSkill[nSlot] > 0)
	{
		AddSystemMessageString("Select both a weapon and a skill for this slot first.");
	}
}

// A skill was dragged to another slot of the panel.
function SwapSlots(int nFrom, int nTo)
{
	local int nValue;
	local int nOldEdit;

	if (nFrom == nTo)
	{
		return;
	}
	nOldEdit = nEdit;
	nValue = nWeapon[nFrom];
	nWeapon[nFrom] = nWeapon[nTo];
	nWeapon[nTo] = nValue;
	nValue = nWeaponClass[nFrom];
	nWeaponClass[nFrom] = nWeaponClass[nTo];
	nWeaponClass[nTo] = nValue;
	nValue = nSkill[nFrom];
	nSkill[nFrom] = nSkill[nTo];
	nSkill[nTo] = nValue;
	nValue = nSkillLevel[nFrom];
	nSkillLevel[nFrom] = nSkillLevel[nTo];
	nSkillLevel[nTo] = nValue;
	nValue = nSkillSub[nFrom];
	nSkillSub[nFrom] = nSkillSub[nTo];
	nSkillSub[nTo] = nValue;
	nValue = nNext[nFrom];
	nNext[nFrom] = nNext[nTo];
	nNext[nTo] = nValue;
	nValue = nNextClass[nFrom];
	nNextClass[nFrom] = nNextClass[nTo];
	nNextClass[nTo] = nValue;
	nEdit = nFrom;
	SaveSlot();
	nEdit = nTo;
	SaveSlot();
	nEdit = nOldEdit;
	if (bEdit)
	{
		SelectSlot(nTo);
	}
}

// Something was dragged out of the panel: empty its slot. The weapon itself stays in the bag.
function OnDropItemSource(string strTarget, ItemInfo infItem)
{
	local int nSlot;
	local int nPart;
	local int nOldEdit;

	if (GetMenu().IsLocked(2))
	{
		return;
	}
	if (GetMenu().IsDraggedOut(strTarget) == false)
	{
		return;
	}
	nSlot = GetSlotNumber(infItem.DragSrcName, "SkillSlot");
	nPart = GetSlotNumber(infItem.DragSrcName, "SkillPart");
	if (nSlot >= 0)
	{
		nOldEdit = nEdit;
		nEdit = nSlot;
		ClearPart(0);
		ClearPart(1);
		ClearPart(2);
		SaveSlot();
		nEdit = nOldEdit;
		RefreshSettings();
	}
	else if (nPart >= 0)
	{
		ClearPart(nPart);
		SaveSlot();
	}
}

function OnRClickItem(string strID, int index)
{
	local int nPart;

	if (GetMenu().IsLocked(2))
	{
		return;
	}
	nPart = GetSlotNumber(strID, "SkillPart");
	if (nPart < 0)
	{
		return;
	}
	ClearPart(nPart);
	SaveSlot();
}

function ClearPart(int nPart)
{
	if (nPart == 0)
	{
		nWeapon[nEdit] = 0;
		nWeaponClass[nEdit] = 0;
	}
	else if (nPart == 1)
	{
		nSkill[nEdit] = 0;
		nSkillLevel[nEdit] = 0;
		nSkillSub[nEdit] = 0;
	}
	else
	{
		nNext[nEdit] = 0;
		nNextClass[nEdit] = 0;
	}
}

function SaveSlot()
{
	local string sSlot;

	sSlot = String(nEdit);
	GetMenu().WriteInt("weapon" $ sSlot, nWeapon[nEdit]);
	GetMenu().WriteInt("weaponid" $ sSlot, nWeaponClass[nEdit]);
	GetMenu().WriteInt("skill" $ sSlot, nSkill[nEdit]);
	GetMenu().WriteInt("skilllevel" $ sSlot, nSkillLevel[nEdit]);
	GetMenu().WriteInt("skillsub" $ sSlot, nSkillSub[nEdit]);
	GetMenu().WriteInt("next" $ sSlot, nNext[nEdit]);
	GetMenu().WriteInt("nextid" $ sSlot, nNextClass[nEdit]);
	RefreshSlots();
	RefreshSettings();
}

function OnDropItem(string strID, ItemInfo infItem, int x, int y)
{
	local int nSlot;
	local int nPart;
	local bool bWeapon;

	if (GetMenu().IsLocked(2))
	{
		return;
	}
	nSlot = GetSlotNumber(strID, "SkillSlot");
	nPart = GetSlotNumber(strID, "SkillPart");
	if (nSlot < 0 && nPart < 0)
	{
		return;
	}
	if (nSlot >= 0 && GetSlotNumber(infItem.DragSrcName, "SkillSlot") >= 0)
	{
		SwapSlots(GetSlotNumber(infItem.DragSrcName, "SkillSlot"), nSlot);
		return;
	}

	bWeapon = class'UIDATA_INVENTORY'.static.HasItem(infItem.ID.ServerID);
	if (bWeapon)
	{
		if (infItem.ItemType != 0)
		{
			AddSystemMessageString("Only a weapon can be put here.");
			return;
		}
	}
	else if (infItem.ItemSubType != 2 || infItem.ID.ClassID <= 0)
	{
		return;
	}

	if (nSlot >= 0)
	{
		if (bEdit == false)
		{
			SetEdit(true);
		}
		SelectSlot(nSlot);
		nPart = 0;
	}

	if (bWeapon == false)
	{
		nSkill[nEdit] = infItem.ID.ClassID;
		nSkillLevel[nEdit] = infItem.Level;
		nSkillSub[nEdit] = infItem.SubLevel;
	}
	else if (nPart == 2)
	{
		nNext[nEdit] = infItem.ID.ServerID;
		nNextClass[nEdit] = infItem.ID.ClassID;
	}
	else
	{
		nWeapon[nEdit] = infItem.ID.ServerID;
		nWeaponClass[nEdit] = infItem.ID.ClassID;
	}
	SaveSlot();
}

// ---- Buttons

function OnClickButton(string strID)
{
	switch (strID)
	{
		case "SkillUnlockedBtn":
			SetEdit(false);
			GetMenu().SetLock(2, true);
			break;
		case "SkillLockedBtn":
			GetMenu().SetLock(2, false);
			break;
		case "SkillEditBtn":
			if (GetMenu().IsLocked(2))
			{
				AddSystemMessageString("Unlock the panel first.");
				break;
			}
			SetEdit(true);
			break;
		case "SkillDoneBtn":
		case "SkillSetClose":
			SetEdit(false);
			break;
		case "SkillSizeBtn":
			if (GetWindowHandle("ItemSkillWnd.SkillSizeWnd").IsShowWindow())
			{
				GetWindowHandle("ItemSkillWnd.SkillSizeWnd").HideWindow();
			}
			else
			{
				SetEdit(false);
				nNewCols = nCols;
				nNewRows = nRows;
				GetMenu().PlacePopup("ItemSkillWnd", "SkillSizeWnd", 0, 200, 108);
				GetSliderCtrlHandle("ItemSkillWnd.SkillSizeWnd.SkillWidthSlider").SetCurrentTick(nCols - 1);
				GetSliderCtrlHandle("ItemSkillWnd.SkillSizeWnd.SkillHeightSlider").SetCurrentTick(nRows - 1);
				ShowNewSize();
			}
			break;
		case "SkillSizeOk":
			GetWindowHandle("ItemSkillWnd.SkillSizeWnd").HideWindow();
			nCols = nNewCols;
			nRows = nNewRows;
			GetMenu().WriteInt("skillcols", nCols);
			GetMenu().WriteInt("skillrows", nRows);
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
	if (strID == "SkillWidthSlider" && iCurrentTick < MAX_COLS)
	{
		nNewCols = iCurrentTick + 1;
		ShowNewSize();
	}
	else if (strID == "SkillHeightSlider" && iCurrentTick < MAX_ROWS)
	{
		nNewRows = iCurrentTick + 1;
		ShowNewSize();
	}
}

function ShowNewSize()
{
	GetTextBoxHandle("ItemSkillWnd.SkillSizeWnd.SkillWidthValue").SetText(String(nNewCols));
	GetTextBoxHandle("ItemSkillWnd.SkillSizeWnd.SkillHeightValue").SetText(String(nNewRows));
}

// A press on a movable small window would move the window and not the item in it, so the
// window can't be moved while the mouse is over one of its slots.
function OnMouseOver(WindowHandle a_WindowHandle)
{
	if (a_WindowHandle.GetParentWindowName() == "SkillSetWnd")
	{
		GetWindowHandle("ItemSkillWnd.SkillSetWnd").SetDraggable(Left(a_WindowHandle.GetWindowName(), 9) != "SkillPart");
	}
}

function OnMouseOut(WindowHandle a_WindowHandle)
{
	if (a_WindowHandle.GetParentWindowName() == "SkillSetWnd")
	{
		GetWindowHandle("ItemSkillWnd.SkillSetWnd").SetDraggable(true);
	}
}
