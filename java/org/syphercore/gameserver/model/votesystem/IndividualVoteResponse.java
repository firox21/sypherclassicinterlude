package org.syphercore.gameserver.model.votesystem;

public class IndividualVoteResponse
{
	private boolean _isVoted;
	private long _diffTime;
	private long _voteSiteTime;
	
	/*
	 * public IndividualVoteResponse() { }
	 */
	
	/**
	 * @param isVoted
	 * @param diffTime
	 * @param voteSiteTime
	 */
	public IndividualVoteResponse(boolean isVoted, long diffTime, long voteSiteTime)
	{
		_isVoted = isVoted;
		_diffTime = diffTime;
		_voteSiteTime = voteSiteTime;
	}
	
	public void setIsVoted(boolean isVoted)
	{
		_isVoted = isVoted;
	}
	
	public void setDiffTime(long diffTime)
	{
		_diffTime = diffTime;
	}
	
	public void setVoteSiteTime(long voteSiteTime)
	{
		_voteSiteTime = voteSiteTime;
	}
	
	public boolean getIsVoted()
	{
		return _isVoted;
	}
	
	public long getDiffTime()
	{
		return _diffTime;
	}
	
	public long getVoteSiteTime()
	{
		return _voteSiteTime;
	}
}