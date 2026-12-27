package org.emrgcore.gameserver.taskmanager.tasks;

import org.emrgcore.gameserver.Shutdown;
import org.emrgcore.gameserver.taskmanager.Task;
import org.emrgcore.gameserver.taskmanager.TaskManager.ExecutedTask;

public class TaskRestart extends Task
{
	private static final String NAME = "restart";
	
	@Override
	public String getName()
	{
		return NAME;
	}
	
	@Override
	public void onTimeElapsed(ExecutedTask task)
	{
		final Shutdown handler = new Shutdown(Integer.parseInt(task.getParams()[2]), true);
		handler.start();
	}
}
