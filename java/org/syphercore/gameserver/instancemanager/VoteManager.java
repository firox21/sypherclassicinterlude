package org.syphercore.gameserver.instancemanager;

import java.util.Collection;
import java.util.HashSet;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ScheduledFuture;

import org.syphercore.Config;
import org.syphercore.commons.threads.ThreadPool;
import org.syphercore.gameserver.data.sql.IndividualVoteTable;
import org.syphercore.gameserver.data.xml.VoteSiteData;
import org.syphercore.gameserver.enums.VoteSite;
import org.syphercore.gameserver.handler.VoteHandler;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.item.instance.Item;
import org.syphercore.gameserver.model.votesystem.IndividualVote;
import org.syphercore.gameserver.model.votesystem.IndividualVoteResponse;
import org.syphercore.gameserver.model.votesystem.RewardVote;
import org.syphercore.gameserver.network.GameClient;
import org.syphercore.gameserver.network.SystemMessageId;
import org.syphercore.gameserver.network.serverpackets.ItemList;
import org.syphercore.gameserver.network.serverpackets.SystemMessage;

public final class VoteManager extends VoteHandler
{
	private ScheduledFuture<?> _updateIndividualVotes;
	
	private Map<String, IndividualVote[]> _foundVoters;
	
	private final ConcurrentHashMap<String, Object> _ipLocks = new ConcurrentHashMap<>();
	
	public VoteManager()
	{
		_foundVoters = new ConcurrentHashMap<>();
		loadVotes();
		stopAutoTasks();
		
		if (Config.CUSTOM_VOTE_ENABLE)
		{
			_updateIndividualVotes = ThreadPool.scheduleAtFixedRate(new AutoUpdateIndividualVotesTask(), 300000, Config.CUSTOM_VOTE_UPDATE);
		}
	}
	
	private void stopAutoTasks()
	{
		if (_updateIndividualVotes != null)
		{
			_updateIndividualVotes.cancel(true);
			_updateIndividualVotes = null;
		}
	}
	
	private Object getIpLock(String ip)
	{
		return _ipLocks.computeIfAbsent(ip, k -> new Object());
	}
	
	public void getReward(Player player, int ordinalSite)
	{
		if (player == null)
		{
			return;
		}
		if (!Config.CUSTOM_VOTE_ENABLE)
		{
			player.sendMessage("The vote reward system is currently disabled.");
			return;
		}
		if (ordinalSite != VoteSite.HOPZONE.ordinal())
		{
			player.sendMessage("Only Hopzone vote rewards are available on this server.");
			return;
		}
		
		final String ip = existIp(player);
		if (ip == null)
		{
			return;
		}
		
		synchronized (getIpLock(ip))
		{
			if (!checkIndividualAvailableVote(player, ordinalSite))
			{
				player.sendMessage(String.format("You can get the reward again on %s at %s", VoteSiteData.getInstance().getSiteName(ordinalSite), getTimeRemainingWithSampleFormat(player, ordinalSite)));
				return;
			}
			
			final IndividualVoteResponse ivr = getIndividualVoteResponse(ordinalSite, ip, player.getAccountName());
			if (ivr == null)
			{
				player.sendMessage("We were unable to verify your vote with: " + VoteSiteData.getInstance().getSiteName(ordinalSite) + ", please try again");
				return;
			}
			if (getTimeRemaining(new IndividualVote(ip, ivr.getVoteSiteTime(), ordinalSite, false)) < 0)
			{
				player.sendMessage("We were unable to verify your vote with: " + VoteSiteData.getInstance().getSiteName(ordinalSite) + ", please try again");
				return;
			}
			if (!ivr.getIsVoted())
			{
				player.sendMessage(String.format("You haven't vote on %s yet!", VoteSiteData.getInstance().getSiteName(ordinalSite)));
				return;
			}
			
			final IndividualVote[] siteVotes = _foundVoters.computeIfAbsent(ip, k -> new IndividualVote[VoteSite.values().length]);
			final IndividualVote existing = siteVotes[ordinalSite];
			if ((existing != null) && existing.getAlreadyRewarded() && (getTimeRemaining(existing) > 0))
			{
				player.sendMessage(String.format("%s: Already rewarded. Available on %s", VoteSiteData.getInstance().getSiteName(ordinalSite), getTimeRemainingWithSampleFormat(player, ordinalSite)));
				return;
			}
			
			if (!deliverRewards(player, ordinalSite))
			{
				player.sendMessage("Could not deliver vote reward. Make sure you have enough inventory space.");
				return;
			}
			
			final IndividualVote rewarded = new IndividualVote(ip, ivr.getDiffTime(), ivr.getVoteSiteTime(), ordinalSite, true);
			siteVotes[ordinalSite] = rewarded;
			IndividualVoteTable.getInstance().SaveVote(rewarded);
			player.sendMessage(String.format("%s: Thank you for voting for our server, your reward has been delivered.", VoteSiteData.getInstance().getSiteName(ordinalSite)));
		}
	}
	
	private boolean deliverRewards(Player player, int ordinalSite)
	{
		final Collection<RewardVote> rewards = VoteSiteData.getInstance().getRewards(ordinalSite);
		if ((rewards == null) || rewards.isEmpty())
		{
			return false;
		}
		
		for (RewardVote reward : rewards)
		{
			if (!player.getInventory().validateCapacityByItemId(reward.getItemId(), reward.getItemCount()))
			{
				player.sendPacket(SystemMessageId.YOUR_INVENTORY_IS_FULL);
				return false;
			}
		}
		
		for (RewardVote reward : rewards)
		{
			final Item added = player.getInventory().addItem("VoteSystem", reward.getItemId(), reward.getItemCount(), player, null);
			if (added == null)
			{
				return false;
			}
			final SystemMessage sm = new SystemMessage(SystemMessageId.YOU_HAVE_EARNED_S2_S1_S);
			sm.addItemName(reward.getItemId());
			sm.addLong(reward.getItemCount());
			player.sendPacket(sm);
		}
		player.sendPacket(new ItemList(player, true));
		return true;
	}
	
	public boolean checkIndividualAvailableVote(Player player, int ordinalSite)
	{
		final String ip = existIp(player);
		if (ip == null)
		{
			return false;
		}
		if (_foundVoters.containsKey(ip))
		{
			final IndividualVote[] ivs = _foundVoters.get(ip);
			if (ivs[ordinalSite] == null)
			{
				return true;
			}
			return getTimeRemaining(ivs[ordinalSite]) < 0;
		}
		return true;
	}
	
	public long getTimeRemaining(IndividualVote iv)
	{
		long timeRemaining = 0L;
		timeRemaining = ((iv.getVotingTimeSite() + (Config.CUSTOM_VOTE_INTERVAL_TOPSITES * 3600000)) - ((iv.getDiffTime() > 0) ? (System.currentTimeMillis() + iv.getDiffTime()) : (System.currentTimeMillis() - iv.getDiffTime())));
		return timeRemaining;
	}
	
	public String getTimeRemainingWithSampleFormat(Player player, int ordinalSite)
	{
		final String ip = existIp(player);
		String timeRemainingWithSampleFormat = "";
		if (_foundVoters.containsKey(ip))
		{
			final IndividualVote[] ivs = _foundVoters.get(ip);
			if (ivs[ordinalSite] != null)
			{
				final IndividualVote iv = ivs[ordinalSite];
				final long timeRemaining = getTimeRemaining(iv);
				if (timeRemaining > 0)
				{
					timeRemainingWithSampleFormat = CalculateTimeRemainingWithSampleDateFormat(timeRemaining);
					return timeRemainingWithSampleFormat;
				}
			}
		}
		return timeRemainingWithSampleFormat;
	}
	
	public String CalculateTimeRemainingWithSampleDateFormat(long timeRemaining)
	{
		long t = timeRemaining / 1000;
		int hours = Math.round(((t / 3600) % 24));
		int minutes = Math.round((t / 60) % 60);
		int seconds = Math.round(t % 60);
		return String.format("%sH:%sm:%ss", hours, minutes, seconds);
	}
	
	public String existIp(Player p)
	{
		
		GameClient client = p.getClient();
		if ((client.getConnection() != null) && (client.getPlayer() != null) && !client.isDetached())
		{
			try
			{
				return client.getIp();
			}
			catch (Exception e)
			{
				LOGGER.warning("VoteManager: unable to resolve player IP for " + p.getName());
			}
		}
		return null;
		
	}
	
	public final void loadVotes()
	{
		_foundVoters = IndividualVoteTable.getInstance().getVotesDB();
	}
	
	public void saveVotes()
	{
		IndividualVoteTable.getInstance().SaveVotes(_foundVoters);
	}
	
	protected synchronized void AutoUpdateIndividualVotes()
	{
		AutoCleanInnecesaryIndividualVotes();
		IndividualVoteTable.getInstance().SaveVotes(_foundVoters);
	}
	
	protected synchronized void AutoCleanInnecesaryIndividualVotes()
	{
		HashSet<IndividualVote> removeVotes = new HashSet<>();
		for (Map.Entry<String, IndividualVote[]> ivs : _foundVoters.entrySet())
		{
			for (IndividualVote individualvote : ivs.getValue())
			{
				if (individualvote == null)
				{
					continue;
				}
				if (getTimeRemaining(individualvote) < 0)
				{
					removeVotes.add(individualvote);
					if (_foundVoters.containsKey(individualvote.getVoterIp()))
					{
						if (_foundVoters.get(individualvote.getVoterIp())[individualvote.getVoteSite()] != null)
						{
							_foundVoters.get(individualvote.getVoterIp())[individualvote.getVoteSite()] = null;
						}
					}
				}
			}
		}
		IndividualVoteTable.getInstance().DeleteVotes(removeVotes);
	}
	
	public void Shutdown()
	{
		AutoCleanInnecesaryIndividualVotes();
		AutoUpdateIndividualVotes();
	}
	
	protected class AutoUpdateIndividualVotesTask implements Runnable
	{
		
		@Override
		public void run()
		{
			AutoUpdateIndividualVotes();
			
		}
		
	}
	
	public static VoteManager getInatance()
	{
		return SingleHolder.INSTANCE;
	}
	
	private static class SingleHolder
	{
		protected static final VoteManager INSTANCE = new VoteManager();
	}
}
