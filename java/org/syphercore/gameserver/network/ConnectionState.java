package org.syphercore.gameserver.network;

public enum ConnectionState
{
	CONNECTED,
	DISCONNECTED,
	CLOSING,
	AUTHENTICATED,
	ENTERING,
	IN_GAME;
}
