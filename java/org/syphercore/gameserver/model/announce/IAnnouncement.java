package org.syphercore.gameserver.model.announce;

import org.syphercore.gameserver.model.interfaces.IDeletable;
import org.syphercore.gameserver.model.interfaces.IStorable;
import org.syphercore.gameserver.model.interfaces.IUpdatable;

public interface IAnnouncement extends IStorable, IUpdatable, IDeletable
{
	int getId();
	
	AnnouncementType getType();
	
	void setType(AnnouncementType type);
	
	boolean isValid();
	
	String getContent();
	
	void setContent(String content);
	
	String getAuthor();
	
	void setAuthor(String author);
}
