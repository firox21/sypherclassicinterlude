package org.syphercore.tools.dbinstaller;

/**
 * Abstract Database Launcher.
 */
public abstract class AbstractDBLauncher
{
	protected static String getArg(String arg, String[] args)
	{
		try
		{
			int i = 0;
			do
			{
				// Nothing is missing here.
			}
			while (!arg.equalsIgnoreCase(args[i++]));
			return args[i];
		}
		catch (Exception e)
		{
			return null;
		}
	}
}
