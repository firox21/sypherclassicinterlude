package org.emrgcore.gameserver.taskmanager.tasks;

import org.emrgcore.gameserver.taskmanager.Task;
import org.emrgcore.gameserver.taskmanager.TaskManager.ExecutedTask;

public class TaskCleanUp extends Task
{
	private static final String NAME = "clean_up";
	
	@Override
	public String getName()
	{
		return NAME;
	}
	
	@Override
	public void onTimeElapsed(ExecutedTask task)
	{
		// Removed with Java 18.
		// System.runFinalization();
		
		System.gc();
	}
}
