package org.syphercore.gameserver.model.olympiad;

import java.util.Set;

import org.syphercore.Config;

public class OlympiadGameNonClassed extends OlympiadGameNormal
{
	public OlympiadGameNonClassed(int id, Participant[] opponents)
	{
		super(id, opponents);
	}
	
	@Override
	public CompetitionType getType()
	{
		return CompetitionType.NON_CLASSED;
	}
	
	@Override
	protected int getDivider()
	{
		return Config.OLYMPIAD_DIVIDER_NON_CLASSED;
	}
	
	protected static OlympiadGameNonClassed createGame(int id, Set<Integer> list)
	{
		final Participant[] opponents = OlympiadGameNormal.createListOfParticipants(list);
		if (opponents == null)
		{
			return null;
		}
		return new OlympiadGameNonClassed(id, opponents);
	}
}
