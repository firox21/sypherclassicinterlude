package org.syphercore.commons.util.file.filter;

/**
 * Specialized {@link ExtFilter} class.<br>
 * Accepts <b>files</b> ending with ".sql" only.
 */
public class SQLFilter extends ExtFilter
{
	public SQLFilter()
	{
		super(".sql");
	}
}
