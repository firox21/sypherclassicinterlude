package org.syphercore.gameserver.model.holders;

public class QuestSoundHtmlHolder
{
	private final String _sound;
	private final String _html;
	
	public QuestSoundHtmlHolder(String sound, String html)
	{
		_sound = sound;
		_html = html;
	}
	
	public String getSound()
	{
		return _sound;
	}
	
	public String getHtml()
	{
		return _html;
	}
}