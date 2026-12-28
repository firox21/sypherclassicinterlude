package org.syphercore.gameserver.model.html;

@FunctionalInterface
public interface IPageHandler
{
	void apply(String bypass, int currentPage, int pages, StringBuilder sb, IBypassFormatter bypassFormatter, IHtmlStyle style);
}