package org.syphercore.gameserver.model.vip;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.function.Consumer;
import java.util.logging.Level;
import java.util.logging.Logger;

import org.syphercore.Config;
import org.syphercore.commons.database.DatabaseFactory;
import org.syphercore.gameserver.data.xml.SkillData;
import org.syphercore.gameserver.data.xml.VipData;
import org.syphercore.gameserver.instancemanager.CharacterPremiumPointsManager;
import org.syphercore.gameserver.enums.ChatType;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.events.Containers;
import org.syphercore.gameserver.model.events.EventType;
import org.syphercore.gameserver.model.events.impl.creature.player.OnPlayerLoad;
import org.syphercore.gameserver.model.events.impl.creature.player.OnPlayerLogin;
import org.syphercore.gameserver.model.events.listeners.ConsumerEventListener;
import org.syphercore.gameserver.model.skill.Skill;
import org.syphercore.gameserver.model.variables.PlayerVariables;
import org.syphercore.gameserver.model.World;
import org.syphercore.gameserver.network.serverpackets.CreatureSay;
import org.syphercore.gameserver.network.serverpackets.ExBRNewIconCashBtnWnd;
import org.syphercore.gameserver.network.serverpackets.vip.ReceiveVipInfo;

/**
 * Live VIP authority: {@code character_variables} ({@link PlayerVariables#VIP_POINTS},
 * {@link PlayerVariables#VIP_EXPIRATION}). {@code character_account_wallet} VIP columns are synced
 * display/admin mirrors only — not authoritative unless VIP code is changed to read wallet directly.
 */
public class VipManager
{
	private static final Logger LOGGER = Logger.getLogger(VipManager.class.getName());

	private static final String DELETE_VIP_VARIABLES = "DELETE FROM character_variables WHERE charId = ? AND var IN (?, ?)";

	private static final byte VIP_MAX_TIER = (byte) Config.VIP_SYSTEM_MAX_TIER;
	
	private final ConsumerEventListener _vipLoginListener = new ConsumerEventListener(null, EventType.ON_PLAYER_LOGIN, (Consumer<OnPlayerLogin>) this::onVipLogin, this);
	
	protected VipManager()
	{
		if (!Config.VIP_SYSTEM_ENABLED)
		{
			return;
		}
		Containers.Global().addListener(new ConsumerEventListener(Containers.Global(), EventType.ON_PLAYER_LOAD, (Consumer<OnPlayerLoad>) this::onPlayerLoaded, this));
	}
	
	private void onPlayerLoaded(OnPlayerLoad event)
	{
		final Player player = event.getPlayer();
		player.setVipTier(getVipTier(player));
		if (player.getVipTier() > 0)
		{
			manageTier(player);
			player.addListener(_vipLoginListener);
		}
		else
		{
			player.sendPacket(new ReceiveVipInfo(player));
			player.sendPacket(new ExBRNewIconCashBtnWnd((byte) 0));
		}
	}
	
	/*
	 * private boolean canReceiveGift(Player player) { if (!Config.VIP_SYSTEM_ENABLED) { return false; } if (player.getVipTier() <= 0) { return false; } return player.getAccountVariables().getLong(AccountVariables.VIP_ITEM_BOUGHT, 0L) <= 0; }
	 */
	
	private void onVipLogin(OnPlayerLogin event)
	{
		final Player player = event.getPlayer();
		player.sendPacket(new ExBRNewIconCashBtnWnd((byte) 0));
		player.removeListener(_vipLoginListener);
		player.sendPacket(new ReceiveVipInfo(player));
	}
	
	public void manageTier(Player player)
	{
		if (!checkVipTierExpiration(player))
		{
			player.sendPacket(new ReceiveVipInfo(player));
		}
		
		if (player.getVipTier() > 1)
		{
			final int oldSkillId = VipData.getInstance().getSkillId((byte) (player.getVipTier() - 1));
			if (oldSkillId > 0)
			{
				final Skill oldSkill = SkillData.getInstance().getSkill(oldSkillId, 1);
				if (oldSkill != null)
				{
					player.removeSkill(oldSkill);
				}
			}
		}
		
		final int skillId = VipData.getInstance().getSkillId(player.getVipTier());
		if (skillId > 0)
		{
			final Skill skill = SkillData.getInstance().getSkill(skillId, 1);
			if (skill != null)
			{
				player.addSkill(skill);
			}
		}
	}
	
	public byte getVipTier(Player player)
	{
		return getVipInfo(player).getTier();
	}
	
	public byte getVipTier(long points)
	{
		byte temp = getVipInfo(points).getTier();
		if (temp > VIP_MAX_TIER)
		{
			temp = VIP_MAX_TIER;
		}
		return temp;
	}
	
	private VipInfo getVipInfo(Player player)
	{
		return getVipInfo(player.getVipPoints());
	}
	
	public float getSilverCoinDropChance(Player player)
	{
		return getVipInfo(player).getSilverCoinChance();
	}
	
	public float getRustyCoinDropChance(Player player)
	{
		return getVipInfo(player).getGoldCoinChance();
	}
	
	private VipInfo getVipInfo(long points)
	{
		for (byte i = 0; i < VipData.getInstance().getVipTiers().size(); i++)
		{
			if (points < VipData.getInstance().getVipTiers().get(i).getPointsRequired())
			{
				byte temp = (byte) (i - 1);
				if (temp > VIP_MAX_TIER)
				{
					temp = VIP_MAX_TIER;
				}
				return VipData.getInstance().getVipTiers().get(temp);
			}
		}
		return VipData.getInstance().getVipTiers().get(VIP_MAX_TIER);
	}
	
	public long getPointsDepreciatedOnLevel(byte vipTier)
	{
		final VipInfo tier = VipData.getInstance().getVipTiers().get(vipTier);
		if (tier == null)
		{
			return 0;
		}
		return tier.getPointsDepreciated();
	}
	
	public long getPointsToLevel(byte vipTier)
	{
		final VipInfo tier = VipData.getInstance().getVipTiers().get(vipTier);
		if (tier == null)
		{
			return 0;
		}
		return tier.getPointsRequired();
	}
	
	/**
	 * Removes VIP from the authoritative source and clears the wallet mirror.
	 * Refreshes in-memory VIP state when the target player is online.
	 *
	 * @param charId character object id
	 * @return {@code true} if the character exists and VIP removal completed
	 */
	public boolean removeVipStatus(int charId)
	{
		if (charId <= 0)
		{
			return false;
		}

		if (!CharacterPremiumPointsManager.getInstance().characterExists(charId))
		{
			LOGGER.warning(getClass().getSimpleName() + ": Cannot remove VIP, character not found: " + charId);
			return false;
		}

		if (!deleteVipVariables(charId))
		{
			return false;
		}

		CharacterPremiumPointsManager.getInstance().clearVipMirror(charId);
		refreshOnlineVipState(World.getInstance().getPlayer(charId));
		return true;
	}

	/**
	 * Removes VIP for the given online player.
	 *
	 * @param player online player
	 * @return {@code true} if VIP removal completed
	 */
	public boolean removeVipStatus(Player player)
	{
		if (player == null)
		{
			return false;
		}
		return removeVipStatus(player.getObjectId());
	}

	private boolean deleteVipVariables(int charId)
	{
		try (Connection con = DatabaseFactory.getConnection();
			PreparedStatement st = con.prepareStatement(DELETE_VIP_VARIABLES))
		{
			st.setInt(1, charId);
			st.setString(2, PlayerVariables.VIP_POINTS);
			st.setString(3, PlayerVariables.VIP_EXPIRATION);
			st.executeUpdate();
			return true;
		}
		catch (SQLException e)
		{
			LOGGER.log(Level.WARNING, getClass().getSimpleName() + ": Could not delete VIP variables for charId " + charId, e);
			return false;
		}
	}

	private void refreshOnlineVipState(Player player)
	{
		if (player == null)
		{
			return;
		}

		player.getVariables().remove(PlayerVariables.VIP_POINTS);
		player.getVariables().remove(PlayerVariables.VIP_EXPIRATION);
		player.getVariables().storeMe();
		removeAllVipSkills(player);
		player.setVipTier((byte) 0);
		player.sendPacket(new ReceiveVipInfo(player));
		player.sendPacket(new ExBRNewIconCashBtnWnd((byte) 0));
	}

	private void removeAllVipSkills(Player player)
	{
		for (byte tier = 1; tier <= VIP_MAX_TIER; tier++)
		{
			final int skillId = VipData.getInstance().getSkillId(tier);
			if (skillId > 0)
			{
				final Skill skill = SkillData.getInstance().getSkill(skillId, 1);
				if (skill != null)
				{
					player.removeSkill(skill);
				}
			}
		}
	}

	public boolean checkVipTierExpiration(Player player)
	{
		final Instant now = Instant.now();
		long currentExpiration = player.getVipTierExpiration();
		
		if (now.isAfter(Instant.ofEpochMilli(currentExpiration)))
		{
			long pointsToDeduct = getPointsDepreciatedOnLevel(player.getVipTier());
			player.updateVipPoints(-pointsToDeduct);
			
			if (player.getVipPoints() > 0)
			{
				long newExpiration = Instant.now().plus(30, ChronoUnit.DAYS).toEpochMilli();
				player.setVipTierExpiration(newExpiration);
				return true;
			}
			player.setVipTier((byte) 0);
			player.sendPacket(new ReceiveVipInfo(player));
			player.sendPacket(new CreatureSay(player, ChatType.WHISPER, "VIP System", "Your VIP status has expired. Thank you for collaborating with the server, if you wish you can activate it again with a new VIP scroll."));
			return false;
		}
		return true;
	}
	
	public static VipManager getInstance()
	{
		return Singleton.INSTANCE;
	}
	
	private static class Singleton
	{
		protected static final VipManager INSTANCE = new VipManager();
	}
}