package org.syphercore.log.formatter;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.logging.Formatter;
import java.util.logging.Level;
import java.util.logging.LogRecord;

import org.syphercore.commons.util.CommonUtil;
import org.syphercore.commons.util.StringUtil;
import org.syphercore.tools.dashboard.bridge.RuntimeManagementAgent;

public class ConsoleLogFormatter extends Formatter
{
	private static final boolean DASHBOARD_MANAGED = RuntimeManagementAgent.isManagedProcess();
	private final SimpleDateFormat dateFmt = new SimpleDateFormat("dd/MM HH:mm:ss");
	
	@Override
	public String format(LogRecord record)
	{
		final StringBuilder output = new StringBuilder(500);
		StringUtil.append(output, "[", dateFmt.format(new Date(record.getMillis())), "] ");
		if (DASHBOARD_MANAGED && (record.getLevel().intValue() >= Level.WARNING.intValue()))
		{
			StringUtil.append(output, "[", record.getLevel().getName(), "] ");
		}
		StringUtil.append(output, record.getMessage(), System.lineSeparator());
		
		if (record.getThrown() != null)
		{
			try
			{
				StringUtil.append(output, CommonUtil.getStackTrace(record.getThrown()), System.lineSeparator());
			}
			catch (Exception ex)
			{
				// Ignore.
			}
		}
		return output.toString();
	}
}
