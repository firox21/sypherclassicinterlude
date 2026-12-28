package org.syphercore.gameserver.model.votesystem;

import java.util.ArrayList;
import java.util.List;

import org.syphercore.gameserver.model.actor.Player;

public class VoteSiteDef {
	private int _siteOrdinal;
	private String _siteName;
	private String _url;
	private final List<RewardVote> _rewards = new ArrayList<>();

	public void setSiteOrdinal(final int siteOrdinal) {
		_siteOrdinal = siteOrdinal;
	}

	public void setSiteName(final String siteName) {
		_siteName = siteName;
	}

	public void setRewardList(final List<RewardVote> rewards) {
		_rewards.addAll(rewards);
	}

	public final int getSiteOrdinal() {
		return _siteOrdinal;
	}

	public final String getSiteName() {
		return _siteName;
	}

	public final List<RewardVote> getRewardList() {
		return _rewards;
	}

	public void setUrl(final String url) {
		_url = url;
	}

	public String getUrl(final Player player) {
		String url = _url;
		if (url != null) {
			url = url.replace("%ip%", player.getIPAddress());
			url = url.replace("%char%", player.getName());
			url = url.replace("%uparam%", "&u");
		}
		return url;
	}
}