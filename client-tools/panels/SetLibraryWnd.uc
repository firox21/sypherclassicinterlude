// Set Library panel: every slot is a saved armor set, one click puts it on.
// The arrow turns the edit mode on and off. There a click on a slot opens its five parts,
// which are filled by dragging armor from the inventory.
class SetLibraryWnd extends UICommonAPI;

const MAX_SETS = 12;
const MAX_PARTS = 5;

var WindowHandle Me;
var int nSize;
var int nNewSize;
var int nEdit;
var bool bEdit;
var int nObject[60];
var int nClass[60];
var int nWornSet[12];
var array<string> aState;

function OnLoad()
{
	Me = GetWindowHandle("SetLibraryWnd");
	aState.Length = MAX_SETS;
	GetTextBoxHandle("SetLibraryWnd.SetSizeWnd.SetSizeTitle").SetText("Size");
	GetButtonHandle("SetLibraryWnd.SetSizeWnd.SetSizeOk").SetNameText("OK");
	GetButtonHandle("SetLibraryWnd.SetSizeBtn").SetTooltipText("Resize");
	GetButtonHandle("SetLibraryWnd.SetEditBtn").SetTooltipText("Edit sets");
	GetButtonHandle("SetLibraryWnd.SetDoneBtn").SetTooltipText("Close editing");
}

function PanelMenuWnd GetMenu()
{
	return PanelMenuWnd(GetScript("PanelMenuWnd"));
}

function LoadPanel()
{
	local int i;

	nSize = GetMenu().ReadInt("setsize", 4);
	if (nSize < 1 || nSize > MAX_SETS)
	{
		nSize = 4;
	}
	for (i = 0; i < MAX_SETS * MAX_PARTS; i++)
	{
		nObject[i] = GetMenu().ReadInt("set" $ String(i), 0);
		nClass[i] = GetMenu().ReadInt("setid" $ String(i), 0);
	}
	Resize();
}

function ShowPanel()
{
	Me.ShowWindow();
	GetWindowHandle("SetLibraryWnd.SetSizeWnd").HideWindow();
	SetEdit(false);
	Resize();
}

function Resize()
{
	local int i;

	for (i = 0; i < MAX_SETS; i++)
	{
		aState[i] = "";
		if (i < nSize)
		{
			GetTextureHandle("SetLibraryWnd.SetPanel" $ String(i)).ShowWindow();
			GetItemWindowHandle("SetLibraryWnd.SetSlot" $ String(i)).ShowWindow();
		}
		else
		{
			GetTextureHandle("SetLibraryWnd.SetPanel" $ String(i)).HideWindow();
			GetItemWindowHandle("SetLibraryWnd.SetSlot" $ String(i)).HideWindow();
		}
	}
	Me.SetWindowSize(24 + nSize * 37, 56);
	RefreshSlots();
}

// ---- Slots

function RefreshSlots()
{
	local int i;
	local int j;
	local int nParts;
	local int nWorn;
	local int nIcon;
	local string sState;
	local ItemInfo info;

	for (i = 0; i < nSize; i++)
	{
		nParts = 0;
		nWorn = 0;
		nIcon = 0;
		sState = "s";
		for (j = MAX_PARTS - 1; j >= 0; j--)
		{
			if (nObject[i * MAX_PARTS + j] > 0)
			{
				// The body armor is the first part, so it wins as the icon of the set.
				nIcon = i * MAX_PARTS + j;
				nParts++;
				if (GetMenu().IsWorn(nObject[nIcon]))
				{
					nWorn++;
				}
			}
			sState = sState $ GetMenu().GetItemState(nObject[i * MAX_PARTS + j]);
		}
		sState = sState $ "w" $ String(nWorn);
		if (sState != aState[i])
		{
			aState[i] = sState;
			nWornSet[i] = 0;
			if (nParts > 0 && nWorn == nParts)
			{
				nWornSet[i] = 1;
			}
			if (nParts == 0)
			{
				info = GetMenu().GetEmptyItem();
			}
			else
			{
				info = GetMenu().GetSavedItem(nObject[nIcon], nClass[nIcon]);
			}
			GetMenu().SetSlotItem("SetLibraryWnd.SetSlot" $ String(i), info);
			if (bEdit && i == nEdit)
			{
				RefreshParts();
			}
		}
	}
	RefreshFrames();
}

// A yellow frame shows the set that is worn. In the edit mode a light one shows the set being edited.
function RefreshFrames()
{
	local int i;
	local bool bFrame;
	local Color frameColor;

	// Yellow for the set that is worn, the light color of the texture for the one that is edited.
	frameColor.R = 255;
	frameColor.G = 255;
	frameColor.B = 255;
	frameColor.A = 255;
	if (bEdit == false)
	{
		frameColor.G = 200;
		frameColor.B = 0;
	}
	for (i = 0; i < MAX_SETS; i++)
	{
		if (bEdit)
		{
			bFrame = i == nEdit;
		}
		else
		{
			bFrame = nWornSet[i] == 1;
		}
		if (bFrame && i < nSize)
		{
			GetTextureHandle("SetLibraryWnd.SetFrame" $ String(i)).SetColorModify(frameColor);
			GetTextureHandle("SetLibraryWnd.SetFrame" $ String(i)).ShowWindow();
		}
		else
		{
			GetTextureHandle("SetLibraryWnd.SetFrame" $ String(i)).HideWindow();
		}
	}
}

function RefreshParts()
{
	local int i;
	local int n;

	for (i = 0; i < MAX_PARTS; i++)
	{
		n = nEdit * MAX_PARTS + i;
		GetMenu().SetSlotItem("SetLibraryWnd.SetPartWnd.SetPart" $ String(i), GetMenu().GetSavedItem(nObject[n], nClass[n]));
		if (nObject[n] > 0)
		{
			GetTextureHandle("SetLibraryWnd.SetPartWnd.SetHint" $ String(i)).HideWindow();
		}
		else
		{
			GetTextureHandle("SetLibraryWnd.SetPartWnd.SetHint" $ String(i)).ShowWindow();
			GetTextureHandle("SetLibraryWnd.SetPartWnd.SetHint" $ String(i)).SetAlpha(70);
		}
	}
}

function SetEdit(bool bNewEdit)
{
	bEdit = bNewEdit;
	if (bEdit)
	{
		GetButtonHandle("SetLibraryWnd.SetEditBtn").HideWindow();
		GetButtonHandle("SetLibraryWnd.SetDoneBtn").ShowWindow();
		SelectSet(0);
	}
	else
	{
		GetButtonHandle("SetLibraryWnd.SetEditBtn").ShowWindow();
		GetButtonHandle("SetLibraryWnd.SetDoneBtn").HideWindow();
		GetWindowHandle("SetLibraryWnd.SetPartWnd").HideWindow();
		RefreshFrames();
	}
}

function SelectSet(int nSet)
{
	nEdit = nSet;
	GetWindowHandle("SetLibraryWnd.SetSizeWnd").HideWindow();
	RefreshFrames();
	GetMenu().PlacePopup("SetLibraryWnd", "SetPartWnd", nSet * 37 - 60, 197, 46);
	RefreshParts();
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
	local int nSet;

	nSet = GetSlotNumber(strID, "SetSlot");
	if (nSet < 0)
	{
		return;
	}
	if (bEdit)
	{
		SelectSet(nSet);
	}
	else
	{
		WearSet(nSet);
	}
}

function WearSet(int nSet)
{
	local int i;
	local string sItems;

	for (i = 0; i < MAX_PARTS; i++)
	{
		if (nObject[nSet * MAX_PARTS + i] > 0)
		{
			sItems = sItems $ " " $ String(nObject[nSet * MAX_PARTS + i]);
		}
	}
	if (sItems != "")
	{
		RequestBypassToServer("panel set" $ sItems);
	}
}

// A set was dragged to another slot of the panel.
function SwapSets(int nFrom, int nTo)
{
	local int i;
	local int nItem;
	local int nItemClass;
	local int nOldEdit;

	if (nFrom == nTo)
	{
		return;
	}
	nOldEdit = nEdit;
	for (i = 0; i < MAX_PARTS; i++)
	{
		nItem = nObject[nFrom * MAX_PARTS + i];
		nItemClass = nClass[nFrom * MAX_PARTS + i];
		nEdit = nFrom;
		SetPart(i, nObject[nTo * MAX_PARTS + i], nClass[nTo * MAX_PARTS + i]);
		nEdit = nTo;
		SetPart(i, nItem, nItemClass);
	}
	nEdit = nOldEdit;
	RefreshSlots();
	if (bEdit)
	{
		SelectSet(nTo);
	}
}

// Something was dragged out of the panel: empty its slot. The items themselves stay in the bag.
function OnDropItemSource(string strTarget, ItemInfo infItem)
{
	local int i;
	local int nSet;
	local int nPart;
	local int nOldEdit;

	if (GetMenu().IsLocked(1))
	{
		return;
	}
	if (GetMenu().IsDraggedOut(strTarget) == false)
	{
		return;
	}
	nSet = GetSlotNumber(infItem.DragSrcName, "SetSlot");
	nPart = GetSlotNumber(infItem.DragSrcName, "SetPart");
	if (nSet >= 0)
	{
		nOldEdit = nEdit;
		nEdit = nSet;
		for (i = 0; i < MAX_PARTS; i++)
		{
			SetPart(i, 0, 0);
		}
		nEdit = nOldEdit;
	}
	else if (nPart >= 0)
	{
		SetPart(nPart, 0, 0);
	}
	RefreshSlots();
	if (bEdit)
	{
		RefreshParts();
	}
}

function OnRClickItem(string strID, int index)
{
	local int nPart;

	if (GetMenu().IsLocked(1))
	{
		return;
	}
	nPart = GetSlotNumber(strID, "SetPart");
	if (nPart >= 0)
	{
		SetPart(nPart, 0, 0);
		RefreshSlots();
	}
}

// ---- Filling a set

// The number of the part, or -1 for an item that is not a part of an armor set.
function int GetPartOf(ItemInfo info)
{
	if (info.SlotBitType == 1024 || info.SlotBitType == 32768 || info.SlotBitType == 131072)
	{
		return 0;
	}
	if (info.SlotBitType == 2048)
	{
		return 1;
	}
	if (info.SlotBitType == 64)
	{
		return 2;
	}
	if (info.SlotBitType == 512)
	{
		return 3;
	}
	if (info.SlotBitType == 4096)
	{
		return 4;
	}
	return -1;
}

function SetPart(int nPart, int nObjectID, int nClassID)
{
	local int n;

	n = nEdit * MAX_PARTS + nPart;
	nObject[n] = nObjectID;
	nClass[n] = nClassID;
	GetMenu().WriteInt("set" $ String(n), nObjectID);
	GetMenu().WriteInt("setid" $ String(n), nClassID);
}

function OnDropItem(string strID, ItemInfo infItem, int x, int y)
{
	local int nSet;
	local int nPart;
	local ItemInfo body;

	if (GetMenu().IsLocked(1))
	{
		return;
	}
	nSet = GetSlotNumber(strID, "SetSlot");
	if (nSet < 0 && GetSlotNumber(strID, "SetPart") < 0)
	{
		return;
	}
	if (nSet >= 0 && GetSlotNumber(infItem.DragSrcName, "SetSlot") >= 0)
	{
		SwapSets(GetSlotNumber(infItem.DragSrcName, "SetSlot"), nSet);
		return;
	}
	// Only items that are in the inventory now, so not a skill or something from a shop.
	if (class'UIDATA_INVENTORY'.static.HasItem(infItem.ID.ServerID) == false)
	{
		return;
	}
	nPart = GetPartOf(infItem);
	if (nPart < 0)
	{
		AddSystemMessageString("Only body armor, helmet, gloves and boots can be put in a set.");
		return;
	}
	if (nSet >= 0)
	{
		if (bEdit == false)
		{
			SetEdit(true);
		}
		SelectSet(nSet);
	}

	SetPart(nPart, infItem.ID.ServerID, infItem.ID.ClassID);
	// A one-piece armor and leggings exclude each other.
	if (nPart == 0 && infItem.SlotBitType != 1024)
	{
		SetPart(1, 0, 0);
	}
	if (nPart == 1 && nObject[nEdit * MAX_PARTS] > 0)
	{
		if (class'UIDATA_INVENTORY'.static.FindItem(nObject[nEdit * MAX_PARTS], body))
		{
			if (body.SlotBitType != 1024)
			{
				SetPart(0, 0, 0);
			}
		}
	}
	RefreshSlots();
	RefreshParts();
}

// ---- Buttons

function OnClickButton(string strID)
{
	switch (strID)
	{
		case "SetUnlockedBtn":
			SetEdit(false);
			GetMenu().SetLock(1, true);
			break;
		case "SetLockedBtn":
			GetMenu().SetLock(1, false);
			break;
		case "SetEditBtn":
			if (GetMenu().IsLocked(1))
			{
				AddSystemMessageString("Unlock the panel first.");
				break;
			}
			SetEdit(true);
			break;
		case "SetDoneBtn":
			SetEdit(false);
			break;
		case "SetSizeBtn":
			if (GetWindowHandle("SetLibraryWnd.SetSizeWnd").IsShowWindow())
			{
				GetWindowHandle("SetLibraryWnd.SetSizeWnd").HideWindow();
			}
			else
			{
				SetEdit(false);
				nNewSize = nSize;
				GetMenu().PlacePopup("SetLibraryWnd", "SetSizeWnd", 0, 200, 84);
				GetSliderCtrlHandle("SetLibraryWnd.SetSizeWnd.SetSizeSlider").SetCurrentTick(nSize - 1);
				ShowNewSize();
			}
			break;
		case "SetSizeOk":
			GetWindowHandle("SetLibraryWnd.SetSizeWnd").HideWindow();
			nSize = nNewSize;
			GetMenu().WriteInt("setsize", nSize);
			Resize();
			break;
	}
}

function OnModifyCurrentTickSliderCtrl(string strID, int iCurrentTick)
{
	// The client also calls this while it creates the slider. The panel does not exist yet then,
	// and asking for one of its parts would make the client create it a second time and crash.
	if (nNewSize == 0)
	{
		return;
	}
	if (strID == "SetSizeSlider" && iCurrentTick >= 0 && iCurrentTick < MAX_SETS)
	{
		nNewSize = iCurrentTick + 1;
		ShowNewSize();
	}
}

function ShowNewSize()
{
	GetTextBoxHandle("SetLibraryWnd.SetSizeWnd.SetSizeValue").SetText(String(nNewSize));
}

// A press on a movable small window would move the window and not the item in it, so the
// window can't be moved while the mouse is over one of its slots.
function OnMouseOver(WindowHandle a_WindowHandle)
{
	if (a_WindowHandle.GetParentWindowName() == "SetPartWnd")
	{
		GetWindowHandle("SetLibraryWnd.SetPartWnd").SetDraggable(Left(a_WindowHandle.GetWindowName(), 7) != "SetPart");
	}
}

function OnMouseOut(WindowHandle a_WindowHandle)
{
	if (a_WindowHandle.GetParentWindowName() == "SetPartWnd")
	{
		GetWindowHandle("SetLibraryWnd.SetPartWnd").SetDraggable(true);
	}
}
