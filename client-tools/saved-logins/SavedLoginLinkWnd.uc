class SavedLoginLinkWnd extends UICommonAPI;

// The "Easy Login Manager" link under the Options link of the login screen.

function OnLoad()
{
	registerState( "SavedLoginLinkWnd", "LoginState" );
}

function OnClickButton( string Name )
{
	if( Name == "linkBtn" )
	{
		SavedLoginWnd(GetScript("SavedLoginWnd")).Toggle();
	}
}
