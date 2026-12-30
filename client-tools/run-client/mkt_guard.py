import shutil,glob,subprocess
for f in glob.glob('/tmp/panels/*.uc'):shutil.copy(f,'/tmp/pt/')
p='/tmp/pt/PanelMenuWnd.uc';s=open(p).read()
def r(o,n):
    global s
    assert o in s,o;s=s.replace(o,n,1)
r('\tRegisterEvent(EV_Restart);','\tRegisterEvent(EV_Restart);\n\tRegisterEvent(EV_ShortcutPageUpdate);')
r('\t\tcase EV_GameStart:','\t\tcase EV_ShortcutPageUpdate:\n\t\t\tif (nTick == 0)\n\t\t\t{\n\t\t\t\tMe.SetTimer(77, 5000);\n\t\t\t}\n\t\t\tbreak;\n\t\tcase EV_GameStart:')
r(' || GetGameStateName() != "GAMINGSTATE"','')
r('GetPlayerInfo(info) == false','false');r('if (info.Name == "")','if (false)')
sets=''.join(f'\t\tWriteInt("set{i}", {900+i});\n\t\tWriteInt("setid{i}", {c});\n' for i,c in enumerate([2382,0,2418,5767,5779,2409,0,2417,5768,5780]) if c)
sk='\t\tWriteInt("skill0", 3132);\n\t\tWriteInt("skilllevel0", 1);\n\t\tWriteInt("weapon0", 950);\n\t\tWriteInt("weaponid0", 6579);\n\t\tWriteInt("next0", 951);\n\t\tWriteInt("nextid0", 6608);\n'
z=''.join(f'\t\tWriteInt("{k}{n}", -1);\n' for k in'xy' for n in(1,2,3))+''.join(f'\t\tWriteInt("lock{n}", 0);\n' for n in(1,2,3))
r('sPlayer = info.Name;','sPlayer = "TestC";\n'+sets+sk+z+'\t\tWriteInt("show1", 1);\n\t\tWriteInt("show2", 1);\n\t\tWriteInt("show3", 1);\n')
r('	local UserInfo info;\n	local int i;\n','	local UserInfo info;\n	local int i;\n	if (TimerID == 77)\n	{\n	Me.KillTimer(77);\n	GetWindowHandle("ShortcutWnd").ShowWindow();\n	ToggleMenu();\n	Me.SetTimer(78, 50);\n	return;\n	}\n	if (TimerID == 78)\n	{\n	GetCheckBoxHandle("PanelMenuWnd.PanelCheck1").SetCheck(GetOptionBool("Game", "IsLockShortcutWnd"));\n	GetCheckBoxHandle("PanelMenuWnd.PanelCheck2").SetCheck(ExtraPanelWnd(GetScript("ExtraPanelWnd")).bGuard);\n	GetCheckBoxHandle("PanelMenuWnd.PanelCheck3").SetCheck(ExtraPanelWnd(GetScript("ExtraPanelWnd")).bOver);\n	return;\n	}\n')
r("	class'UIDATA_ITEM'.static.GetItemInfo(GetItemID(nClassID), info);",'''	info.ID = GetItemID(nClassID);
	info.ID.ServerID = nObjectID;
	info.Name = "Item" $ String(nClassID);
	info.IconName = "icon.armor_t01_u_i00";
	if (nClassID == 2409 || nClassID == 6579)
	{
		info.IconName = "icon.armor_t01_g_i00";
	}''')
r('''	if (class'UIDATA_INVENTORY'.static.HasItem(nObjectID) == false)
	{
		return false;
	}
	return class'UIDATA_INVENTORY'.static.IsEquipItem(nObjectID) == false;''','	return nObjectID < 905;')
open(p,'w').write(s)
s=open('/tmp/pt/ItemSkillWnd.uc').read()
import re
s=re.sub(r"info\.(Name|IconName|Description) = class'UIDATA_SKILL'.*\n",lambda m:'info.'+m[1]+' = "'+('icon.armor_t01_b_i00' if m[1]=='IconName' else 'Skill')+'";\n',s)
s=s.replace('info.ItemSubType = 2;','info.ItemSubType = 0;')
open('/tmp/pt/ItemSkillWnd.uc','w').write(s)
e=open('/tmp/pt/ExtraPanelWnd.uc').read()
e=e.replace('\tMe.SetWindowSize(','\tfor (i = 0; i < MAX_SLOTS; i++)\n\t{\n\t\tGetWindowHandle("ExtraPanelWnd.ExtraSlot" $ String(i)).SetTooltipType("");\n\t}\n\tMe.SetWindowSize(',1)
open('/tmp/pt/ExtraPanelWnd.uc','w').write(e)
print(subprocess.run('cd /tmp;python3 pt/build_panels_u.py|tail -1',shell=True,capture_output=True,text=True).stdout)
