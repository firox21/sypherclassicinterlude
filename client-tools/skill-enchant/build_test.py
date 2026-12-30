"""Skill enchant window: Interface.u part. Input: the player's current Interface.u (folder D of upk.py), output /tmp/client/out/Interface.u.
MagicSkillWnd opens the enchant drawer on Classic servers too and has no Learn Skill tab, MagicSkillDrawerWnd gets Auto-enchant.
Same method as auto-enchant/build_u.py, for two classes."""
import sys;sys.path.insert(0,'/tmp')
s=open('/tmp/build_ae.py').read()
exec(s[:s.index("cls=CL['itemenchantwnd']")])
base=CL['uicommonapi']
def func(s,name):
    m=re.search(r'function (?:\w+ )?'+name+r'\s*\(',s);return m.start(),re.compile(r'\n}').search(s,m.start()).end()
def edit(s,name,old,new,count=1):
    a,b=func(s,name);f=s[a:b];assert f.count(old)==count,(name,old,f.count(old));return s[:a]+f.replace(old,new)+s[b:]
def source(cls):
    ti=next(i for i,e in enumerate(q.exp) if e[3]=='ScriptText' and e[2]==cls[1])
    return ti,q.text(ti).replace('\r\n','\n')
W1=CL['magicskillwnd'];W2=CL['magicskilldrawerwnd']
t1,src1=source(W1);t2,src2=source(W2);assert 'bAutoRun' not in src2
# ---------------- MagicSkillWnd ----------------
n1=src1
a,b=func(n1,'checkClassicForm');n1=n1[:a]+'function checkClassicForm() \n{\n	ResearchButton.setButtonName(2070);\n}'+n1[b:]
n1=edit(n1,'OnClickButton','''		if ( getInstanceUIData().getIsClassicServer() ) 
		{
			class'UIAPI_WINDOW'.static.HideWindow("MagicSkillWnd");		
		}
		else 
		{
			script_a''','''		{
			script_a''')
n1=edit(n1,'OnDropItem','''		if ( getInstanceUIData().getIsClassicServer() )
		{ 
''','''		if ( false )
		{ 
''')
a,b=func(n1,'externalCallLearnSkill');n1=n1[:a]+'''function externalCallLearnSkill()
{
	m_wndTop.ShowWindow();
	m_wndTop.SetFocus();
}'''+n1[b:]
a,b=func(n1,'isSkillLearnTab');n1=n1[:a]+'function bool isSkillLearnTab()\n{\n	return false;\n}'+n1[b:]
n1=edit(n1,'OnShow','	RequestSkillList();\n','	GetWindowHandle( "MagicSkillWnd.SkillTrain" ).HideWindow();\n	RequestSkillList();\n')
n1=edit(n1,'OnClickItem','	if ( InStr( strID ,"ASkillItem" ) > -1','''	if ( InStr( strID ,"PSkillItem" ) > -1 && index>-1 && Drawer.IsShowWindow() )
	{
		GroupID = int(Right(strID, 1));
		if(m_Item_p[GroupID].GetItem(index, infItem))
		{
			script_a = MagicSkillDrawerWnd(GetScript("MagicSkillDrawerWnd"));
			script_a.handleSetCurrentSkill( infItem );
		}
		return;
	}
	if ( InStr( strID ,"ASkillItem" ) > -1''')
F1=('checkClassicForm','OnClickItem','OnClickButton','OnDropItem','externalCallLearnSkill','isSkillLearnTab','OnShow')
# ---------------- MagicSkillDrawerWnd ----------------
n2=src2
n2=edit(n2,'Initialize','	EnchantProgressAnim.hidewindow();\n','	EnchantProgressAnim.hidewindow();\n	enchatTypeRadioBtn[2].HideWindow();\n	GetCheckBoxHandle( "MagicSkillDrawerWnd.chkSkillAuto" ).SetTooltipCustomType( MakeTooltipSimpleText( "The skill will be improved automatically until the selected level is reached or resources run out." ) );\n	ShowAutoBox();\n')
n2=edit(n2,'onShow','	SetAdenaSpInfo () ;','	enchatTypeRadioBtn[2].HideWindow();\n	ShowAutoBox();\n	SetAdenaSpInfo () ;')
n2=edit(n2,'onHide','{	\n','{	\n	StopAuto();\n')
n2=edit(n2,'OnClickButton','		rootID = int(Right(Name, 1));		\n','		StopAuto();\n		rootID = int(Right(Name, 1));		\n')
n2=edit(n2,'OnClickCheckBox','	byRadioButton( strID );\n','''	if ( strID == "chkSkillAuto" )
	{
		ShowAutoBox();
		if ( GetCheckBoxHandle( "MagicSkillDrawerWnd.chkSkillAuto" ).IsChecked() ) GetEditBoxHandle( "MagicSkillDrawerWnd.edSkillTarget" ).SetFocus();
		return;
	}
	StopAuto();
	byRadioButton( strID );
''')
n2=edit(n2,'OnbtnResearchClick','	DialogSetID','''	if ( bAutoRun )
	{
		StopAuto();
		return;
	}
	if ( IsAutoWanted() && !CheckAutoTarget() ) return;
	DialogSetID''')
n2=edit(n2,'HandleDialogOK','			btnResearch.DisableWindow();\n','''			btnResearch.DisableWindow();
			LastRoute = curWantedSubLevel / ENCHANT_TYPE_UINT;
			if ( IsAutoWanted() && CheckAutoTarget() ) StartAuto();
''')
n2=edit(n2,'handleSetCurrentSkill',') return;\n',') return;\n	StopAuto();\n	LastRoute = 0;\n')
n2=edit(n2,'OnEVSkillEnchantInfoWndAddSkill','	ResearchRootBTN[index].EnableWindow();\n','''	ResearchRootBTN[index].EnableWindow();
	if ( curSubLevel == 0 && LastRoute > 0 && iSubLevel / ENCHANT_TYPE_UINT == LastRoute ) OnResearchRootBTNClick(index);
''')
n2=edit(n2,'OnEVSkillEnchantInfoWndShow','	Me.Setfocus();		\n','	Me.Setfocus();		\n	if ( bAutoRun && !bAutoWait && AutoReached() ) FinishAuto();\n')
n2=edit(n2,'OnEvent','			OnEVSkillEnchantInfoWndAddExtendInfo(param);			\n','			OnEVSkillEnchantInfoWndAddExtendInfo(param);			\n			bShort = !btnResearch.IsEnableWindow();\n')
a,b=func(n2,'OnEvent');n2=n2[:b-1]+'	PinAuto();\n	if ( bAutoRun ) ShowStop();\n}'+n2[b:]
a,b=func(n2,'OnEVSkillEnchantResult')
n2=n2[:b-1]+'	if ( bAutoRun ) HandleAutoResult();\n}'+n2[b:]
F2=('Initialize','onShow','onHide','OnClickButton','OnClickCheckBox','OnbtnResearchClick','HandleDialogOK','handleSetCurrentSkill','OnEVSkillEnchantInfoWndAddSkill','OnEVSkillEnchantInfoWndShow','OnEVSkillEnchantResult','OnEvent')
ADDED='''function bool IsAutoWanted()
{
	return ( GetCheckBoxHandle( "MagicSkillDrawerWnd.chkSkillAuto" ).IsChecked() && ( EnchantState == ENCHANT_NORMAL || EnchantState == ENCHANT_SAFETY ) );
}

function bool CheckAutoTarget()
{
	AutoTarget = int( GetEditBoxHandle( "MagicSkillDrawerWnd.edSkillTarget" ).GetString() );
	if ( AutoTarget > MAX_ENCHANT_LEVEL )
	{
		AutoTarget = MAX_ENCHANT_LEVEL;
		GetEditBoxHandle( "MagicSkillDrawerWnd.edSkillTarget" ).SetString( string( AutoTarget ) );
	}
	if ( AutoTarget <= int( curSubLevel % ENCHANT_TYPE_UINT ) )
	{
		AddSystemMessageString( "Auto enchant: set a level higher than +" $ string( int( curSubLevel % ENCHANT_TYPE_UINT ) ) );
		return false;
	}
	return true;
}

function PinAuto()
{
	GetCheckBoxHandle( "MagicSkillDrawerWnd.chkSkillAuto" ).SetAnchor( "MagicSkillDrawerWnd.SafeEnchant", "TopLeft", "TopLeft", 149, 0 );
	GetEditBoxHandle( "MagicSkillDrawerWnd.edSkillTarget" ).SetAnchor( "MagicSkillDrawerWnd.SafeEnchant", "TopLeft", "TopLeft", 246, -3 );
}

function ShowAutoBox()
{
	PinAuto();
	if ( GetCheckBoxHandle( "MagicSkillDrawerWnd.chkSkillAuto" ).IsChecked() )
	{
		if ( GetEditBoxHandle( "MagicSkillDrawerWnd.edSkillTarget" ).GetString() == "" ) GetEditBoxHandle( "MagicSkillDrawerWnd.edSkillTarget" ).SetString( string( MAX_ENCHANT_LEVEL ) );
		GetEditBoxHandle( "MagicSkillDrawerWnd.edSkillTarget" ).ShowWindow();
	}
	else
	{
		GetEditBoxHandle( "MagicSkillDrawerWnd.edSkillTarget" ).HideWindow();
	}
}

function ShowStop()
{
	btnResearch.SetNameText( "Stop Auto-enchant" );
	btnResearch.EnableWindow();
}

function StartAuto()
{
	bAutoRun = true;
	bAutoWait = true;
	AutoSkill = curSkillID;
	AutoState = EnchantState;
	GetCheckBoxHandle( "MagicSkillDrawerWnd.chkSkillAuto" ).DisableWindow();
	GetEditBoxHandle( "MagicSkillDrawerWnd.edSkillTarget" ).DisableWindow();
	ShowStop();
	Me.KillTimer( 7702 );
	Me.SetTimer( 7702, 6000 );
}

function StopAuto()
{
	if ( !bAutoRun ) return;
	bAutoRun = false;
	Me.KillTimer( 7702 );
	GetCheckBoxHandle( "MagicSkillDrawerWnd.chkSkillAuto" ).EnableWindow();
	GetEditBoxHandle( "MagicSkillDrawerWnd.edSkillTarget" ).EnableWindow();
	setTextByEnchantType();
	if ( bAutoWait || bShort ) btnResearch.DisableWindow();
	bAutoWait = false;
}

function EndAuto()
{
	StopAuto();
	GetCheckBoxHandle( "MagicSkillDrawerWnd.chkSkillAuto" ).SetCheck( false );
	ShowAutoBox();
}

function bool AutoReached()
{
	return ( curSubLevel / ENCHANT_TYPE_UINT == LastRoute && ( enableTrain == 0 || int( curSubLevel % ENCHANT_TYPE_UINT ) >= AutoTarget ) );
}

function HandleAutoResult()
{
	bAutoWait = false;
	Me.KillTimer( 7702 );
	Me.SetTimer( 7702, 100 );
}

function OnTimer( int TimerID )
{
	if ( TimerID == 77 )
	{
		Me.KillTimer( 77 );
		GetWindowHandle( "MagicSkillWnd" ).ShowWindow();
		Me.ShowWindow();
		MockSetup();
		Me.SetTimer( 78, 1500 );
		return;
	}
	if ( TimerID == 78 )
	{
		Me.KillTimer( 78 );
		Me.KillTimer( 78 );
		return;
	}
	if ( TimerID == 74 || TimerID == 75 || TimerID == 76 ) { MockTimer( TimerID ); return; }
	if ( TimerID != 7702 ) return;
	Me.KillTimer( 7702 );
	if ( !bAutoRun ) return;
	if ( !bAutoWait && AutoReached() )
	{
		FinishAuto();
		return;
	}
	if ( bAutoWait || bShort || !Me.IsShowWindow() || curSkillID != AutoSkill || EnchantState != AutoState || enableTrain == 0 || needSPConsume > GetUserSP() || needAdena > GetAdena() )
	{
		EndAuto();
		AddSystemMessageString( "Auto enchant stopped: check SP, adena and codex." );
		return;
	}
	bAutoWait = true;
	Me.SetTimer( 7702, 6000 );
	RequestExEnchantSkill( EnchantState, curWantedSkillID, curLevel, curWantedSubLevel );
}

function MockLog( string k, int v )
{
	SetINIInt( "T", k, v, "test.ini" );
}

function MockSetup()
{
	local ItemInfo info;
	GetWindowHandle( "MagicSkillWnd.PSkill.PSkill0.PSkillItem0" ).SetTooltipType( "" );
	GetWindowHandle( "MagicSkillWnd.PSkill.PSkill1.PSkillItem1" ).SetTooltipType( "" );
	GetWindowHandle( "MagicSkillWnd.ASkill.ASkill0.ASkillItem0" ).SetTooltipType( "" );
	GetWindowHandle( "MagicSkillDrawerWnd.ResearchSkillIcon" ).SetTooltipType( "" );
	info.ID.ClassID = 229;
	info.Level = 7;
	info.Name = "Fast Mana Recovery";
	info.IconName = "icon.skill0229";
	GetItemWindowHandle( "MagicSkillWnd.PSkill.PSkill0.PSkillItem0" ).AddItem( info );
	GetItemWindowHandle( "MagicSkillWnd.PSkill.PSkill1.PSkillItem1" ).AddItem( info );
	info.ID.ClassID = 1230;
	info.Level = 5;
	GetItemWindowHandle( "MagicSkillWnd.ASkill.ASkill0.ASkillItem0" ).AddItem( info );
}

function MockInfo( int id, int lv, int sub )
{
	mId = id;
	mLv = lv;
	MockLog( "info", id );
	Me.SetTimer( 76, 150 );
}

function MockDetail( int st, int id, int lv, int sub )
{
	mWant = sub;
	MockLog( "detail", sub );
	Me.SetTimer( 75, 150 );
}

function MockEnchant( int st, int id, int lv, int sub )
{
	mN = mN + 1;
	mWant = sub;
	MockLog( "try" $ string( mN ), sub );
	Me.SetTimer( 74, 150 );
}

function MockTimer( int TimerID )
{
	local string p;
	Me.KillTimer( TimerID );
	if ( TimerID == 74 )
	{
		if ( mN == 2 ) mSub = 0; else mSub = mWant;
		if ( mN == 2 ) ParamAdd( p, "success", "0" ); else ParamAdd( p, "success", "1" );
		ExecuteEvent( EV_SkillEnchantResult, p );
	}
	if ( TimerID == 75 )
	{
		ParamAdd( p, "SkillID", string( mId ) );
		ParamAdd( p, "Level", string( mLv ) );
		ParamAdd( p, "SubLevel", string( mWant ) );
		ParamAdd( p, "Percent", "97" );
		ParamAdd( p, "ItemSort", "2" );
		ParamAdd( p, "ItemClassID_0", "6622" );
		ParamAdd( p, "ItemClassID_1", "57" );
		ParamAdd( p, "ItemNum_0", "0" );
		ParamAdd( p, "ItemNum_1", "0" );
		ParamAdd( p, "SPConsume", "0" );
		ExecuteEvent( EV_SkillEnchantInfoWndAddExtendInfo, p );
		return;
	}
	p = "";
	ParamAdd( p, "EnableTrain", "1" );
	ParamAdd( p, "Count", "1" );
	ParamAdd( p, "SkillID", string( mId ) );
	ParamAdd( p, "CurSkillLevel", string( mLv ) );
	ParamAdd( p, "CurSkillSubLevel", string( mSub ) );
	ExecuteEvent( EV_SkillEnchantInfoWndShow, p );
	p = "";
	ParamAdd( p, "iID", string( mId ) );
	ParamAdd( p, "iLevel", string( mLv ) );
	if ( mSub == 0 ) ParamAdd( p, "iSubLevel", "1001" ); else ParamAdd( p, "iSubLevel", string( mSub + 1 ) );
	ExecuteEvent( EV_SkillEnchantInfoWndAddSkill, p );
}

function FinishAuto()
{
	local string strParam;
	EndAuto();
	if ( curSubLevel == 1030 ) enchatTypeRadioBtn[0].HideWindow();
	if ( mN == 32 ) enchatTypeRadioBtn[1].HideWindow();
	AddSystemMessageString( "Auto enchant successful!" );
	ParamAdd( strParam, "MsgType", "1" );
	ParamAdd( strParam, "WindowType", "8" );
	ParamAdd( strParam, "FontType", "1" );
	ParamAdd( strParam, "BackgroundType", "0" );
	ParamAdd( strParam, "LifeTime", "5000" );
	ParamAdd( strParam, "AnimationType", "1" );
	ParamAdd( strParam, "Msg", "Auto enchant successful!" );
	ParamAdd( strParam, "MsgColorR", "255" );
	ParamAdd( strParam, "MsgColorG", "150" );
	ParamAdd( strParam, "MsgColorB", "149" );
	ExecuteEvent( EV_ShowScreenMessage, strParam );
}
'''
VARS=[('bool','bAutoRun'),('bool','bAutoWait'),('int','AutoTarget'),('int','AutoSkill'),('int','AutoState'),('int','LastRoute'),('bool','bShort'),('int','mId'),('int','mLv'),('int','mWant'),('int','mSub'),('int','mN')]
n2=n2.replace('\nfunction OnLoad()','\n'+''.join('var %s %s;\n'%v for v in VARS)+'\nfunction OnLoad()',1)+'\n'+ADDED
n2=edit(n2,'OnRegisterEvent','	RegisterEvent( EV_DialogOK );\n','	RegisterEvent( EV_DialogOK );\n	RegisterEvent( EV_ShortcutPageUpdate );\n')
n2=edit(n2,'OnEvent','		case EV_DialogOK:\n','		case EV_ShortcutPageUpdate:\n			Me.SetTimer( 77, 5000 );\n			break;\n		case EV_DialogOK:\n')
n2=n2.replace('RequestExEnchantSkillInfoDetail(','MockDetail(').replace('RequestExEnchantSkillInfo(','MockInfo(').replace('RequestExEnchantSkill(','MockEnchant(')
a,b=func(n2,'OnbtnResearchClick');f=n2[a:b];f=re.sub(r'DialogShow\([^;]*;','HandleDialogOK();',f);n2=n2[:a]+f+n2[b:]
a,b=func(n2,'HandleDialogOK');f=n2[a:b];f=re.sub(r'if\( !DialogIsMine\(\) \)\s*return;','',f).replace('switch( DialogGetID() )','switch( DIALOGID_ResearchClick )');n2=n2[:a]+f+n2[b:]
ADDED=re.sub(r'AddSystemMessageString\([^;]*;','MockLog( "msg", 1 );',ADDED).replace('ExecuteEvent( EV_ShowScreenMessage, strParam );','')
def strip(t,head,rep):
    while head in t:
        a=t.index(head);i=t.index('(',a);k=0
        while 1:
            k+={'(':1,')':-1}.get(t[i],0);i+=1
            if k==0:break
        t=t[:a]+rep+t[i:]
    return t
for _f in ('SetCurSkillInfo','SetAfterSkillInfo','setBTNTooltip','getEnchantSkillName','OnEVSkillEnchantInfoWndAddSkill','SetEnchantConsumeInfo'):
    a,b=func(n2,_f);f=re.sub(r'//[^\n]*','',n2[a:b]);f0=n2[a:b]
    f=re.sub(r'(?<![\w.])GetSkillInfo\([^;]*;','',f);f=strip(f,"class'UIDATA_ITEM'.static.GetItemInfo",'').replace('InventoryItem.GetItem(InventoryItem.FindItem( haguinID ), SupportInfo);','')
    f=re.sub(r"class'UIDATA_SKILL'\.static\.\w+",'ZZ',f);f=f.replace('int(EShortCutItemType.SCIT_SKILL)','0');f=strip(f,'ZZ','""');n2=n2[:a]+f+n2[b:]
    if _f=='setBTNTooltip':a,b=func(n2,_f);n2=n2[:a]+n2[a:b].split('{')[0]+'{\n	mN = mN;\n}'+n2[b:]
    if _f not in F2:F2=F2+(_f,)
ADDED=ADDED.replace('RequestExEnchantSkill(','MockEnchant(')
F2=F2+('OnRegisterEvent','OnResearchRootBTNClick')
cls=W2;ci=cls[1]-1;ti=t2;src=src2;new=n2
mid=s[s.index('# ---------------- objects'):s.index('# patched functions')]
i0=mid.index('cvars=[');i1=mid.index('\n',i0)
mid=mid[:i0]+'cvars=[prop((t,),n,cls,0) for t,n in VARS]'+mid[i1:]
SRC0=s;mid=mid.replace("['getisbreakable']) if k.cls=='Function')","['handlesetcurrentskill']) if k.cls=='Function')").replace("g.locals['eetcitemtype']","g.locals['a_iteminfo']").replace("impcls('ByteProperty')\n","impcls('StructProperty')\n");SRC0=s;exec(mid);s=SRC0
def patch(cls,src,new,fns):
    for fn in fns:
        f=next(x for x in (info(('Interface',k)) for k in q.kids[cls[1]][fn.lower()]) if x.cls=='Function')
        bs={k.lower():v for k,v in bodies(src)};bn={k.lower():v for k,v in bodies(new)}
        comp=lambda t:final(uc.body(cls,t[fn.lower()],f.locals,f.ret),lambda r:REV[r],N)
        assert bs[fn.lower()]!=bn[fn.lower()],fn
        try:
            if comp(bs)!=(f.code,f.size):print('differs',fn)
        except Exception as e:print('skip check',fn,e)
        c,size=comp(bn);i=f.o[1]-1;e=q.exp[i];old=q.d[e[6]:e[6]+e[5]];n=f.spos-e[6]
        assert old[n:n+len(f.code)]==f.code
        put(i,old[:n-4]+struct.pack('<I',size)+c+old[n+len(f.code):]);print('patched',fn,f.size,'->',size)
patch(W1,src1,n1,F1);patch(W2,src2,n2,F2)
for ti,new in((t1,n1),(t2,n2)):
    e=q.exp[ti];_,p=q.ci(e[6]);head=q.d[e[6]:p+8];l,p2=q.ci(p+8);enc=q.d[p2:p2+l-1]
    if l>0:t=new.replace('\n','\r\n').encode('cp949')+b'\0';put(ti,head+wci(len(t))+t)
    else:t=new.replace('\n','\r\n').encode('utf-16le')+b'\0\0';put(ti,head+wci(-(len(t)//2))+t)
tail=s[s.index('# ---------------- write'):].replace("open('/tmp/client/out/ItemEnchantWnd.uc','w').write(new)","open('/tmp/client/test/MagicSkillWnd.uc','w').write(n1);open('/tmp/client/test/MagicSkillDrawerWnd.uc','w').write(n2)")
exec(tail.replace('/tmp/client/out','/tmp/client/test'))
