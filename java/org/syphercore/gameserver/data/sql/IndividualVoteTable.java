package org.syphercore.gameserver.data.sql;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.logging.Logger;

import org.syphercore.commons.database.DatabaseFactory;
import org.syphercore.gameserver.enums.VoteSite;
import org.syphercore.gameserver.model.votesystem.IndividualVote;

public final class IndividualVoteTable
{
	private static final Logger LOGGER = Logger.getLogger(IndividualVoteTable.class.getName());
	private final Map<String, IndividualVote[]> _votes;
	
	private IndividualVoteTable()
	{
		_votes = new HashMap<>();
		loadVotes();
	}
	
	public void loadVotes()
	{
		
		_votes.clear();
		try (Connection con = DatabaseFactory.getConnection();
			PreparedStatement ps = con.prepareStatement("SELECT voterIp,voteSite,diffTime,votingTimeSite,alreadyRewarded FROM individualvotes");
			ResultSet rs = ps.executeQuery();)
		{
			while (rs.next())
			{
				final IndividualVote iv = new IndividualVote(rs.getString("voterIp"), rs.getLong("diffTime"), rs.getLong("votingTimeSite"), rs.getInt("voteSite"), rs.getBoolean("alreadyRewarded"));
				IndividualVote[] ivs = _votes.get(iv.getVoterIp());
				if (ivs == null)
				{
					ivs = new IndividualVote[VoteSite.values().length];
					_votes.put(iv.getVoterIp(), ivs);
				}
				if (ivs[iv.getVoteSite()] == null)
				{
					ivs[iv.getVoteSite()] = iv;
				}
			}
		}
		catch (SQLException e)
		{
			e.printStackTrace();
		}
		
	}
	
	public void SaveVotes(Map<String, IndividualVote[]> votes)
	{
		
		if (votes == null)
		{
			return;
		}
		if (votes.size() == 0)
		{
			return;
		}
		try (Connection con = DatabaseFactory.getConnection();
			PreparedStatement ps = con.prepareStatement("INSERT INTO individualvotes(voterIp,voteSite,diffTime,votingTimeSite,alreadyRewarded) VALUES(?,?,?,?,?) ON DUPLICATE KEY UPDATE " + "voterIp = VALUES(voterIp), voteSite = VALUES(voteSite), diffTime = VALUES(diffTime), votingTimeSite = VALUES(votingTimeSite),alreadyRewarded = VALUES(alreadyRewarded)");)
		{
			
			for (Map.Entry<String, IndividualVote[]> ivm : votes.entrySet())
			{
				for (IndividualVote iv : ivm.getValue())
				{
					if (iv == null)
					{
						continue;
					}
					ps.setString(1, iv.getVoterIp());
					ps.setInt(2, iv.getVoteSite());
					ps.setLong(3, iv.getDiffTime());
					ps.setLong(4, iv.getVotingTimeSite());
					ps.setBoolean(5, iv.getAlreadyRewarded());
					ps.addBatch();
				}
			}
			ps.executeBatch();
		}
		catch (SQLException e)
		{
			e.printStackTrace();
		}
	}
	
	public void SaveVote(IndividualVote vote)
	{
		
		if (vote == null)
		{
			return;
		}
		
		try (Connection con = DatabaseFactory.getConnection();
			PreparedStatement ps = con.prepareStatement("INSERT INTO individualvotes(voterIp,voteSite,diffTime,votingTimeSite,alreadyRewarded) VALUES(?,?,?,?,?) ON DUPLICATE KEY UPDATE " + "voterIp = VALUES(voterIp), voteSite = VALUES(voteSite), diffTime = VALUES(diffTime), votingTimeSite = VALUES(votingTimeSite), alreadyRewarded = VALUES(alreadyRewarded)");)
		{
			ps.setString(1, vote.getVoterIp());
			ps.setInt(2, vote.getVoteSite());
			ps.setLong(3, vote.getDiffTime());
			ps.setLong(4, vote.getVotingTimeSite());
			ps.setBoolean(5, vote.getAlreadyRewarded());
			ps.executeUpdate();
		}
		catch (SQLException e)
		{
			e.printStackTrace();
		}
	}
	
	public void DeleteVotes(HashSet<IndividualVote> deleteVotes)
	{
		if (deleteVotes == null)
		{
			return;
		}
		if (deleteVotes.size() == 0)
		{
			return;
		}
		try (Connection con = DatabaseFactory.getConnection();
			PreparedStatement ps = con.prepareStatement("DELETE FROM individualvotes WHERE voterIp = ? AND voteSite = ?"))
		{
			for (IndividualVote iv : deleteVotes)
			{
				ps.setString(1, iv.getVoterIp());
				ps.setInt(2, iv.getVoteSite());
				ps.addBatch();
			}
			final int[] result = ps.executeBatch();
			LOGGER.info(result.length + " Innecesary votes has been deleted");
		}
		catch (SQLException e)
		{
			e.printStackTrace();
		}
	}
	
	public Map<String, IndividualVote[]> getVotesDB()
	{
		return _votes;
	}
	
	public static final IndividualVoteTable getInstance()
	{
		return SingleHolder.INSTANCE;
	}
	
	private static final class SingleHolder
	{
		protected static final IndividualVoteTable INSTANCE = new IndividualVoteTable();
	}
}