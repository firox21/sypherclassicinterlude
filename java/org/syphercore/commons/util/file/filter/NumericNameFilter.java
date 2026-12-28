package org.syphercore.commons.util.file.filter;

import java.io.File;

/**
 * Specialized {@link XMLFilter} class.<br>
 * Accepts <b>files</b> matching "numbers".xml only.
 */
public class NumericNameFilter extends XMLFilter
{
	@Override
	public boolean accept(File f)
	{
		return super.accept(f) && f.getName().matches("\\d+\\.xml");
	}
}
