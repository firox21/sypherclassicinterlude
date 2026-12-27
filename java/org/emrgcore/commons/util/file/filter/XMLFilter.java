package org.emrgcore.commons.util.file.filter;

/**
 * Specialized {@link ExtFilter} class.<br>
 * Accepts files ending with ".xml" only.
 */
public class XMLFilter extends ExtFilter
{
	public XMLFilter()
	{
		super(".xml");
	}
}
