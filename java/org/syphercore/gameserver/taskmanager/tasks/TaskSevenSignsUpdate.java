package org.syphercore.gameserver.taskmanager.tasks;

import org.syphercore.gameserver.model.sevensigns.SevenSigns;
import org.syphercore.gameserver.model.sevensigns.SevenSignsFestival;
import org.syphercore.gameserver.taskmanager.Task;
import org.syphercore.gameserver.taskmanager.TaskManager;
import org.syphercore.gameserver.taskmanager.TaskManager.ExecutedTask;
import org.syphercore.gameserver.taskmanager.TaskTypes;

/**
 * Updates all data for the Seven Signs and Festival of Darkness engines, when time is elapsed.
 */
public class TaskSevenSignsUpdate extends Task
{
	private static final String NAME = "seven_signs_update";
	
	@Override
	public String getName()
	{
		return NAME;
	}
	
	@Override
	public void onTimeElapsed(ExecutedTask task)
	{
		try
		{
			SevenSigns.getInstance().saveSevenSignsStatus();
			if (!SevenSigns.getInstance().isSealValidationPeriod())
			{
				SevenSignsFestival.getInstance().saveFestivalData(false);
			}
			LOGGER.info("SevenSigns: Data updated successfully.");
		}
		catch (Exception e)
		{
			LOGGER.warning(getClass().getSimpleName() + ": SevenSigns: Failed to save Seven Signs configuration: " + e.getMessage());
		}
	}
	
	@Override
	public void initializate()
	{
		super.initializate();
		TaskManager.addUniqueTask(NAME, TaskTypes.TYPE_FIXED_SHEDULED, "1800000", "1800000", "");
	}
}
