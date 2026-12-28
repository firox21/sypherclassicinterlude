package org.syphercore.gameserver.model.html.formatters;

import org.syphercore.gameserver.model.html.IBypassFormatter;

public class DefaultFormatter implements IBypassFormatter
{
	public static final DefaultFormatter INSTANCE = new DefaultFormatter();
	
	@Override
	public String formatBypass(String bypass, int page)
	{
		return bypass + " " + page;
	}
}
