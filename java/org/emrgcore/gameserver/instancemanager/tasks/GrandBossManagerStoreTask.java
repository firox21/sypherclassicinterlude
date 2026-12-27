package org.emrgcore.gameserver.instancemanager.tasks;

import org.emrgcore.gameserver.instancemanager.GrandBossManager;

public class GrandBossManagerStoreTask implements Runnable
{
	@Override
	public void run()
	{
		GrandBossManager.getInstance().storeMe();
	}
}