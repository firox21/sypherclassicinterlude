package org.syphercore.gameserver.instancemanager.tasks;

import org.syphercore.gameserver.instancemanager.GrandBossManager;

public class GrandBossManagerStoreTask implements Runnable
{
	@Override
	public void run()
	{
		GrandBossManager.getInstance().storeMe();
	}
}