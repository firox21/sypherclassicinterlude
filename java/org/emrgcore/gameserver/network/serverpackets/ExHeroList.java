package org.emrgcore.gameserver.network.serverpackets;

import java.util.Map;

import org.emrgcore.commons.network.WritableBuffer;
import org.emrgcore.gameserver.model.StatSet;
import org.emrgcore.gameserver.model.olympiad.Hero;
import org.emrgcore.gameserver.model.olympiad.Olympiad;
import org.emrgcore.gameserver.network.GameClient;
import org.emrgcore.gameserver.network.ServerPackets;

public class ExHeroList extends ServerPacket
{
	private final Map<Integer, StatSet> _heroList;
	
	public ExHeroList()
	{
		_heroList = Hero.getInstance().getHeroes();
	}
	
	@Override
	public void writeImpl(GameClient client, WritableBuffer buffer)
	{
		ServerPackets.EX_HERO_LIST.writeId(this, buffer);
		buffer.writeInt(_heroList.size());
		for (StatSet hero : _heroList.values())
		{
			buffer.writeString(hero.getString(Olympiad.CHAR_NAME));
			buffer.writeInt(hero.getInt(Olympiad.CLASS_ID));
			buffer.writeString(hero.getString(Hero.CLAN_NAME, ""));
			buffer.writeInt(hero.getInt(Hero.CLAN_CREST, 0));
			buffer.writeString(hero.getString(Hero.ALLY_NAME, ""));
			buffer.writeInt(hero.getInt(Hero.ALLY_CREST, 0));
			buffer.writeInt(hero.getInt(Hero.COUNT));
			buffer.writeInt(0);
		}
	}
}
