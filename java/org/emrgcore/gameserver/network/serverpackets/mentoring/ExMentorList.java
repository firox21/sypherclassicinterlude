package org.emrgcore.gameserver.network.serverpackets.mentoring;

import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;

import org.emrgcore.commons.network.WritableBuffer;
import org.emrgcore.gameserver.enums.CategoryType;
import org.emrgcore.gameserver.instancemanager.MentorManager;
import org.emrgcore.gameserver.model.Mentee;
import org.emrgcore.gameserver.model.actor.Player;
import org.emrgcore.gameserver.network.GameClient;
import org.emrgcore.gameserver.network.ServerPackets;
import org.emrgcore.gameserver.network.serverpackets.ServerPacket;

public class ExMentorList extends ServerPacket
{
	private final int _type;
	private final Collection<Mentee> _mentees;
	
	public ExMentorList(Player player)
	{
		if (player.isMentor())
		{
			_type = 1;
			_mentees = MentorManager.getInstance().getMentees(player.getObjectId());
		}
		else if (player.isMentee())
		{
			_type = 2;
			_mentees = Arrays.asList(MentorManager.getInstance().getMentor(player.getObjectId()));
		}
		else if (player.isInCategory(CategoryType.SIXTH_CLASS_GROUP)) // Not a mentor, Not a mentee, so can be a mentor
		{
			_mentees = Collections.emptyList();
			_type = 1;
		}
		else
		{
			_mentees = Collections.emptyList();
			_type = 0;
		}
	}
	
	@Override
	public void writeImpl(GameClient client, WritableBuffer buffer)
	{
		ServerPackets.EX_MENTOR_LIST.writeId(this, buffer);
		buffer.writeInt(_type);
		buffer.writeInt(0);
		buffer.writeInt(_mentees.size());
		for (Mentee mentee : _mentees)
		{
			buffer.writeInt(mentee.getObjectId());
			buffer.writeString(mentee.getName());
			buffer.writeInt(mentee.getClassId());
			buffer.writeInt(mentee.getLevel());
			buffer.writeInt(mentee.isOnlineInt());
		}
	}
}
