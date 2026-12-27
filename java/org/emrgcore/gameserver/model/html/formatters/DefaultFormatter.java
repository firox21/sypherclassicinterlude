package org.emrgcore.gameserver.model.html.formatters;

import org.emrgcore.gameserver.model.html.IBypassFormatter;

public class DefaultFormatter implements IBypassFormatter
{
	public static final DefaultFormatter INSTANCE = new DefaultFormatter();
	
	@Override
	public String formatBypass(String bypass, int page)
	{
		return bypass + " " + page;
	}
}
