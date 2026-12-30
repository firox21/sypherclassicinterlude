class SavedLoginWnd extends UICommonAPI;

// L2 Sypher saved logins. The logins are kept in clear text in the player's system folder, never on the server.
const INI = "L2Sypher_easylogin.ini";
const SEC = "EasyLogin";
const MAXLOGINS = 200;

var bool bWide;
var bool bPlaced;

function OnRegisterEvent()
{
	RegisterEvent( EV_LoginBegin );
}

function OnLoad()
{
	registerState( "SavedLoginWnd", "LoginState" );
	SetClosingOnESC();
}

function OnEvent( int Event_ID, string param )
{
	if( Event_ID == EV_LoginBegin )
	{
		if( ReadValue("ShowOnLogin") == "1" )
		{
			Open();
		}
	}
}

function string ReadValue( string key )
{
	local string value;
	value = "";
	GetINIString( SEC, key, value, INI );
	return value;
}

function WriteValue( string key, string value )
{
	SetINIString( SEC, key, value, INI );
}

function int Count()
{
	local int n;
	n = int( ReadValue("Count") );
	if( n > MAXLOGINS )
	{
		n = MAXLOGINS;
	}
	return n;
}

function Toggle()
{
	local WindowHandle Me;
	Me = GetWindowHandle( "SavedLoginWnd" );
	if( Me.IsShowWindow() )
	{
		Me.HideWindow();
	}
	else
	{
		Open();
		Me.SetFocus();
	}
}

function Open()
{
	local WindowHandle Me;
	Me = GetWindowHandle( "SavedLoginWnd" );
	Me.SetWindowTitle( "L2 Sypher - Saved Logins" );
	GetTextBoxHandle("SavedLoginWnd.lblDesc").SetText( "Description" );
	GetTextBoxHandle("SavedLoginWnd.lblID").SetText( "ID" );
	GetTextBoxHandle("SavedLoginWnd.lblPass").SetText( "Password" );
	GetTextBoxHandle("SavedLoginWnd.note1").SetText( "Please note that saved logins are stored in" );
	GetTextBoxHandle("SavedLoginWnd.note2").SetText( "clear text in the file L2Sypher_easylogin.ini," );
	GetTextBoxHandle("SavedLoginWnd.note3").SetText( "located in your Lineage II system folder." );
	GetTextBoxHandle("SavedLoginWnd.note4").SetText( "It is also possible to edit this file by hand." );
	GetTextBoxHandle("SavedLoginWnd.note5").SetText( "Up to 200 accounts can be stored." );
	GetCheckBoxHandle("SavedLoginWnd.chkStreamer").SetCheck( ReadValue("Streamer") == "1" );
	GetCheckBoxHandle("SavedLoginWnd.chkShow").SetCheck( ReadValue("ShowOnLogin") == "1" );
	GetEditBoxHandle("SavedLoginWnd.pwBox").SetEditType( "password" );
	ApplyStreamer();
	SetWide( bWide );
	Me.ShowWindow();
	if( !bPlaced )
	{
		bPlaced = true;
		Me.MoveTo( 78, 100 );
	}
	LoadList( int( ReadValue("Last") ) );
}

function SetWide( bool b )
{
	local WindowHandle Me;
	bWide = b;
	Me = GetWindowHandle( "SavedLoginWnd" );
	if( b )
	{
		Me.SetWindowSize( 588, 351 );
	}
	else
	{
		Me.SetWindowSize( 242, 351 );
	}
	Part( "rightBack", b );
	Part( "lblDesc", b );
	Part( "lblID", b );
	Part( "lblPass", b );
	Part( "descBox", b );
	Part( "idBox", b );
	Part( "pwBox", b );
	Part( "addBtn", b );
	Part( "saveBtn", b );
	Part( "delBtn", b );
	Part( "note1", b );
	Part( "note2", b );
	Part( "note3", b );
	Part( "note4", b );
	Part( "note5", b );
	Part( "chkStreamer", b );
	Part( "chkShow", b );
}

function Part( string part, bool b )
{
	local WindowHandle w;
	w = GetWindowHandle( "SavedLoginWnd." $ part );
	if( b )
	{
		w.ShowWindow();
	}
	else
	{
		w.HideWindow();
	}
}

function ApplyStreamer()
{
	if( ReadValue("Streamer") == "1" )
	{
		GetEditBoxHandle("SavedLoginWnd.idBox").SetEditType( "password" );
	}
	else
	{
		GetEditBoxHandle("SavedLoginWnd.idBox").SetEditType( "normal" );
	}
}

function LoadList( int selected )
{
	local ListCtrlHandle list;
	local LVDataRecord record;
	local int i;
	local int n;
	local bool bHide;

	list = GetListCtrlHandle( "SavedLoginWnd.idList" );
	list.DeleteAllItem();
	bHide = ReadValue("Streamer") == "1";
	n = Count();
	record.LVDataList.Length = 2;
	for( i = 1 ; i <= n ; i++ )
	{
		record.LVDataList[0].szData = ReadValue( "desc" $ i );
		if( bHide )
		{
			record.LVDataList[1].szData = "********";
		}
		else
		{
			record.LVDataList[1].szData = ReadValue( "id" $ i );
		}
		list.InsertRecord( record );
	}
	if( selected >= n )
	{
		selected = n - 1;
	}
	if( n > 0 )
	{
		if( selected < 0 )
		{
			selected = 0;
		}
		list.SetSelectedIndex( selected, true );
		ShowLogin( selected + 1 );
	}
	else
	{
		ShowLogin( 0 );
	}
}

function ShowLogin( int slot )
{
	local string desc;
	local string id;
	local string pw;

	if( slot > 0 )
	{
		desc = ReadValue( "desc" $ slot );
		id = ReadValue( "id" $ slot );
		pw = ReadValue( "pw" $ slot );
	}
	GetEditBoxHandle("SavedLoginWnd.descBox").SetString( desc );
	GetEditBoxHandle("SavedLoginWnd.idBox").SetString( id );
	GetEditBoxHandle("SavedLoginWnd.pwBox").SetString( pw );
}

function int Selected()
{
	return GetListCtrlHandle( "SavedLoginWnd.idList" ).GetSelectedIndex() + 1;
}

function StoreFields( int slot )
{
	WriteValue( "desc" $ slot, GetEditBoxHandle("SavedLoginWnd.descBox").GetString() );
	WriteValue( "id" $ slot, GetEditBoxHandle("SavedLoginWnd.idBox").GetString() );
	WriteValue( "pw" $ slot, GetEditBoxHandle("SavedLoginWnd.pwBox").GetString() );
}

// writes the file at once, so a crash or a killed client loses nothing
function Flush()
{
	RefreshINI( INI );
}

function AddLogin()
{
	local int n;
	n = Count();
	if( n >= MAXLOGINS || GetEditBoxHandle("SavedLoginWnd.idBox").GetString() == "" )
	{
		return;
	}
	n = n + 1;
	StoreFields( n );
	WriteValue( "Count", string( n ) );
	Flush();
	LoadList( n - 1 );
}

function SaveLogin()
{
	local int slot;
	slot = Selected();
	if( slot < 1 || slot > Count() )
	{
		AddLogin();
		return;
	}
	if( GetEditBoxHandle("SavedLoginWnd.idBox").GetString() == "" )
	{
		return;
	}
	StoreFields( slot );
	Flush();
	LoadList( slot - 1 );
}

function DeleteLogin()
{
	local int slot;
	local int n;
	local int i;
	slot = Selected();
	n = Count();
	if( slot < 1 || slot > n )
	{
		return;
	}
	for( i = slot ; i < n ; i++ )
	{
		WriteValue( "desc" $ i, ReadValue( "desc" $ (i + 1) ) );
		WriteValue( "id" $ i, ReadValue( "id" $ (i + 1) ) );
		WriteValue( "pw" $ i, ReadValue( "pw" $ (i + 1) ) );
	}
	WriteValue( "desc" $ n, "" );
	WriteValue( "id" $ n, "" );
	WriteValue( "pw" $ n, "" );
	WriteValue( "Count", string( n - 1 ) );
	Flush();
	LoadList( slot - 1 );
}

function LoginSelected()
{
	local int slot;
	local string id;
	local string pw;
	slot = Selected();
	if( slot < 1 || slot > Count() )
	{
		return;
	}
	id = ReadValue( "id" $ slot );
	pw = ReadValue( "pw" $ slot );
	if( id == "" || pw == "" )
	{
		return;
	}
	WriteValue( "Last", string( slot - 1 ) );
	Flush();
	SaveLastLoginID( id );
	RequestLogin( id, pw, 0 );
}

function OnClickButton( string Name )
{
	switch( Name )
	{
		case "loginBtn":
			LoginSelected();
			break;
		case "managerBtn":
			SetWide( !bWide );
			break;
		case "addBtn":
			AddLogin();
			break;
		case "saveBtn":
			SaveLogin();
			break;
		case "delBtn":
			DeleteLogin();
			break;
	}
}

function OnClickCheckBox( string Name )
{
	if( Name == "chkStreamer" )
	{
		if( GetCheckBoxHandle("SavedLoginWnd.chkStreamer").IsChecked() )
		{
			WriteValue( "Streamer", "1" );
		}
		else
		{
			WriteValue( "Streamer", "0" );
		}
		Flush();
		ApplyStreamer();
		LoadList( Selected() - 1 );
	}
	else if( Name == "chkShow" )
	{
		if( GetCheckBoxHandle("SavedLoginWnd.chkShow").IsChecked() )
		{
			WriteValue( "ShowOnLogin", "1" );
		}
		else
		{
			WriteValue( "ShowOnLogin", "0" );
		}
		Flush();
	}
}

function OnClickListCtrlRecord( string ListCtrlID )
{
	ShowLogin( Selected() );
}

function OnDBClickListCtrlRecord( string ListCtrlID )
{
	LoginSelected();
}

function OnReceivedCloseUI()
{
	PlayConsoleSound(IFST_WINDOW_CLOSE);
	GetWindowHandle( "SavedLoginWnd" ).HideWindow();
}
