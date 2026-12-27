package org.emrgcore.gameserver.model.announce;

import org.emrgcore.gameserver.model.interfaces.IDeletable;
import org.emrgcore.gameserver.model.interfaces.IStorable;
import org.emrgcore.gameserver.model.interfaces.IUpdatable;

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
