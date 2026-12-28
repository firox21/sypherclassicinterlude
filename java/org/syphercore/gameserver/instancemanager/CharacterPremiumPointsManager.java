package org.syphercore.gameserver.instancemanager;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;

import org.syphercore.commons.database.DatabaseFactory;
import org.syphercore.gameserver.model.variables.PlayerVariables;

/**
 * Manages per-character Emerge Coin ({@code emerge_coin}) and wallet identity rows.
 * <p>
 * Live VIP authority is {@code character_variables} ({@link PlayerVariables#VIP_POINTS},
 * {@link PlayerVariables#VIP_EXPIRATION}). {@code character_account_wallet.vip_expiration} and
 * {@code vip_points} are synced display/admin mirror fields only — not authoritative unless VIP
 * runtime code is updated to read from wallet directly. Use {@link org.syphercore.gameserver.model.vip.VipManager#removeVipStatus(int)}
 * to remove VIP properly.
 */
public final class CharacterPremiumPointsManager
{
	private static final Logger LOGGER = Logger.getLogger(CharacterPremiumPointsManager.class.getName());

	private static final String ACCOUNT_PRIME_POINTS_VAR = "PRIME_POINTS";

	private static final String SELECT_CHAR_INFO = "SELECT charId, account_name, char_name FROM characters WHERE charId = ? LIMIT 1";
	private static final String SELECT_CHAR_BY_NAME = "SELECT charId, account_name FROM characters WHERE char_name = ? LIMIT 1";

	private static final String SELECT_EMERGE_COIN = "SELECT emerge_coin FROM character_account_wallet WHERE charId = ?";
	private static final String ENSURE_WALLET = "INSERT INTO character_account_wallet (charId, account_name, char_name, emerge_coin, vip_expiration, vip_points) VALUES (?, ?, ?, 0, 0, 0) ON DUPLICATE KEY UPDATE account_name = VALUES(account_name), char_name = VALUES(char_name)";
	private static final String UPDATE_IDENTITY = "UPDATE character_account_wallet SET account_name = ?, char_name = ? WHERE charId = ?";
	private static final String SAVE_EMERGE_COIN = "INSERT INTO character_account_wallet (charId, account_name, char_name, emerge_coin) VALUES (?, ?, ?, ?) ON DUPLICATE KEY UPDATE account_name = VALUES(account_name), char_name = VALUES(char_name), emerge_coin = VALUES(emerge_coin)";
	private static final String ADD_EMERGE_COIN = "INSERT INTO character_account_wallet (charId, account_name, char_name, emerge_coin) VALUES (?, ?, ?, ?) ON DUPLICATE KEY UPDATE emerge_coin = emerge_coin + VALUES(emerge_coin), account_name = VALUES(account_name), char_name = VALUES(char_name)";
	private static final String DEDUCT_EMERGE_COIN = "UPDATE character_account_wallet SET emerge_coin = emerge_coin - ? WHERE charId = ? AND emerge_coin >= ?";

	private static final String SELECT_ACCOUNT_PRIME_POINTS = "SELECT value FROM account_gsdata WHERE account_name = ? AND var = ? FOR UPDATE";
	private static final String DELETE_ACCOUNT_PRIME_POINTS = "DELETE FROM account_gsdata WHERE account_name = ? AND var = ?";

	private static final String SELECT_CHAR_VARIABLE = "SELECT val FROM character_variables WHERE charId = ? AND var = ? LIMIT 1";
	// Mirror-only VIP columns; live VIP is read from character_variables.
	private static final String UPSERT_WALLET_VIP = "INSERT INTO character_account_wallet (charId, account_name, char_name, emerge_coin, vip_expiration, vip_points) VALUES (?, ?, ?, 0, ?, ?) ON DUPLICATE KEY UPDATE vip_expiration = VALUES(vip_expiration), vip_points = VALUES(vip_points), account_name = VALUES(account_name), char_name = VALUES(char_name)";
	private static final String CLEAR_WALLET_VIP = "UPDATE character_account_wallet SET vip_expiration = 0, vip_points = 0 WHERE charId = ?";

	protected CharacterPremiumPointsManager()
	{
	}

	public int loadPoints(int charId, String accountName, String charName)
	{
		if (charId <= 0)
		{
			return 0;
		}

		final String safeAccount = normalize(accountName);
		final String safeName = normalize(charName);
		ensureWalletRow(charId, safeAccount, safeName);
		claimPendingAccountPoints(charId, safeAccount, safeName);
		syncVipFromCharacterVariables(charId, safeAccount, safeName);
		return readEmergeCoin(charId);
	}

	public void syncWalletIdentity(int charId, String accountName, String charName)
	{
		if ((charId <= 0) || (accountName == null) || accountName.isEmpty() || (charName == null) || charName.isEmpty())
		{
			return;
		}

		ensureWalletRow(charId, accountName, charName);
		try (Connection con = DatabaseFactory.getConnection();
			PreparedStatement st = con.prepareStatement(UPDATE_IDENTITY))
		{
			st.setString(1, accountName);
			st.setString(2, charName);
			st.setInt(3, charId);
			st.executeUpdate();
		}
		catch (SQLException e)
		{
			LOGGER.log(Level.WARNING, getClass().getSimpleName() + ": Could not update wallet identity for charId " + charId, e);
		}
	}

	/**
	 * Mirrors live VIP values from {@code character_variables} into wallet display columns.
	 * Does not change in-game VIP; wallet VIP fields are not authoritative.
	 * @param charId the character object id
	 * @param accountName the account name for wallet identity
	 * @param charName the character name for wallet identity
	 * @param vipPoints live VIP points to mirror
	 * @param vipExpiration live VIP expiration timestamp to mirror
	 */
	public void syncVipToWallet(int charId, String accountName, String charName, long vipPoints, long vipExpiration)
	{
		if (charId <= 0)
		{
			return;
		}

		final String safeAccount = !normalize(accountName).isEmpty() ? normalize(accountName) : resolveAccountName(charId);
		final String safeName = !normalize(charName).isEmpty() ? normalize(charName) : resolveCharName(charId);
		final long safeVipPoints = clampUnsignedInt(vipPoints);
		final long safeVipExpiration = Math.max(vipExpiration, 0L);

		if ((safeVipPoints == 0) && (safeVipExpiration == 0))
		{
			clearVipMirror(charId);
			return;
		}

		ensureWalletRow(charId, safeAccount, safeName);
		try (Connection con = DatabaseFactory.getConnection();
			PreparedStatement st = con.prepareStatement(UPSERT_WALLET_VIP))
		{
			st.setInt(1, charId);
			st.setString(2, safeAccount);
			st.setString(3, safeName);
			st.setLong(4, safeVipExpiration);
			st.setLong(5, safeVipPoints);
			st.executeUpdate();
		}
		catch (SQLException e)
		{
			LOGGER.log(Level.WARNING, getClass().getSimpleName() + ": Could not sync VIP mirror to wallet for charId " + charId, e);
		}
	}

	/**
	 * Clears wallet VIP mirror columns only. Does not remove live VIP from {@code character_variables}.
	 * @param charId the character object id
	 */
	public void clearVipMirror(int charId)
	{
		try (Connection con = DatabaseFactory.getConnection();
			PreparedStatement st = con.prepareStatement(CLEAR_WALLET_VIP))
		{
			st.setInt(1, charId);
			st.executeUpdate();
		}
		catch (SQLException e)
		{
			LOGGER.log(Level.WARNING, getClass().getSimpleName() + ": Could not clear wallet VIP mirror for charId " + charId, e);
		}
	}

	private void syncVipFromCharacterVariables(int charId, String accountName, String charName)
	{
		final long vipPoints = readCharacterVariableLong(charId, PlayerVariables.VIP_POINTS);
		final long vipExpiration = readCharacterVariableLong(charId, PlayerVariables.VIP_EXPIRATION);
		syncVipToWallet(charId, accountName, charName, vipPoints, vipExpiration);
	}

	private long readCharacterVariableLong(int charId, String var)
	{
		try (Connection con = DatabaseFactory.getConnection();
			PreparedStatement st = con.prepareStatement(SELECT_CHAR_VARIABLE))
		{
			st.setInt(1, charId);
			st.setString(2, var);
			try (ResultSet rs = st.executeQuery())
			{
				if (rs.next())
				{
					return parsePositiveLong(rs.getString("val"));
				}
			}
		}
		catch (SQLException e)
		{
			LOGGER.log(Level.WARNING, getClass().getSimpleName() + ": Could not read character variable " + var + " for charId " + charId, e);
		}
		return 0L;
	}

	public void claimPendingAccountPoints(int charId, String accountName, String charName)
	{
		if ((charId <= 0) || (accountName == null) || accountName.isEmpty())
		{
			return;
		}

		final String safeName = (charName != null) && !charName.isEmpty() ? charName : resolveCharName(charId);

		try (Connection con = DatabaseFactory.getConnection())
		{
			final boolean initialAutoCommit = con.getAutoCommit();
			try
			{
				con.setAutoCommit(false);
				int pending = 0;
				try (PreparedStatement st = con.prepareStatement(SELECT_ACCOUNT_PRIME_POINTS))
				{
					st.setString(1, accountName);
					st.setString(2, ACCOUNT_PRIME_POINTS_VAR);
					try (ResultSet rs = st.executeQuery())
					{
						if (rs.next())
						{
							pending = parsePositivePoints(rs.getString("value"));
						}
					}
				}

				if (pending > 0)
				{
					try (PreparedStatement st = con.prepareStatement(ADD_EMERGE_COIN))
					{
						st.setInt(1, charId);
						st.setString(2, accountName);
						st.setString(3, safeName);
						st.setInt(4, pending);
						st.executeUpdate();
					}
					try (PreparedStatement st = con.prepareStatement(DELETE_ACCOUNT_PRIME_POINTS))
					{
						st.setString(1, accountName);
						st.setString(2, ACCOUNT_PRIME_POINTS_VAR);
						st.executeUpdate();
					}
				}
				con.commit();
			}
			catch (Exception e)
			{
				try
				{
					con.rollback();
				}
				catch (SQLException rollbackEx)
				{
					LOGGER.log(Level.WARNING, getClass().getSimpleName() + ": Rollback failed while claiming pending Emerge Coin for charId " + charId, rollbackEx);
				}
				LOGGER.log(Level.WARNING, getClass().getSimpleName() + ": Failed to claim pending Emerge Coin for charId " + charId, e);
			}
			finally
			{
				try
				{
					con.setAutoCommit(initialAutoCommit);
				}
				catch (SQLException restoreEx)
				{
					LOGGER.log(Level.WARNING, getClass().getSimpleName() + ": Could not restore autoCommit after claiming pending Emerge Coin for charId " + charId, restoreEx);
				}
			}
		}
		catch (SQLException e)
		{
			LOGGER.log(Level.WARNING, getClass().getSimpleName() + ": Database error while claiming pending Emerge Coin for charId " + charId, e);
		}
	}

	private int readEmergeCoin(int charId)
	{
		try (Connection con = DatabaseFactory.getConnection();
			PreparedStatement st = con.prepareStatement(SELECT_EMERGE_COIN))
		{
			st.setInt(1, charId);
			try (ResultSet rs = st.executeQuery())
			{
				if (rs.next())
				{
					return Math.max(rs.getInt("emerge_coin"), 0);
				}
			}
		}
		catch (SQLException e)
		{
			LOGGER.log(Level.WARNING, getClass().getSimpleName() + ": Could not load Emerge Coin for charId " + charId, e);
		}
		return 0;
	}

	public void savePoints(int charId, String accountName, String charName, int points)
	{
		if (charId <= 0)
		{
			return;
		}

		final String safeAccount = normalize(accountName);
		final String safeName = normalize(charName);
		final int safePoints = Math.max(points, 0);
		ensureWalletRow(charId, safeAccount, safeName);
		try (Connection con = DatabaseFactory.getConnection();
			PreparedStatement st = con.prepareStatement(SAVE_EMERGE_COIN))
		{
			st.setInt(1, charId);
			st.setString(2, safeAccount);
			st.setString(3, safeName);
			st.setInt(4, safePoints);
			st.executeUpdate();
		}
		catch (SQLException e)
		{
			LOGGER.log(Level.WARNING, getClass().getSimpleName() + ": Could not save Emerge Coin for charId " + charId, e);
		}
	}

	public boolean deductPoints(int charId, int amount)
	{
		if ((charId <= 0) || (amount <= 0))
		{
			return false;
		}

		try (Connection con = DatabaseFactory.getConnection();
			PreparedStatement st = con.prepareStatement(DEDUCT_EMERGE_COIN))
		{
			st.setInt(1, amount);
			st.setInt(2, charId);
			st.setInt(3, amount);
			return st.executeUpdate() > 0;
		}
		catch (SQLException e)
		{
			LOGGER.log(Level.WARNING, getClass().getSimpleName() + ": Could not deduct Emerge Coin for charId " + charId, e);
			return false;
		}
	}

	public boolean addPoints(int charId, String accountName, int amount)
	{
		if ((charId <= 0) || (amount <= 0) || (accountName == null) || accountName.isEmpty())
		{
			return false;
		}

		if (!validateCharacterOwnership(charId, accountName))
		{
			LOGGER.warning(getClass().getSimpleName() + ": Account " + accountName + " does not own charId " + charId);
			return false;
		}

		final String charName = resolveCharName(charId);
		try (Connection con = DatabaseFactory.getConnection();
			PreparedStatement st = con.prepareStatement(ADD_EMERGE_COIN))
		{
			st.setInt(1, charId);
			st.setString(2, accountName);
			st.setString(3, charName);
			st.setInt(4, amount);
			st.executeUpdate();
			return true;
		}
		catch (SQLException e)
		{
			LOGGER.log(Level.WARNING, getClass().getSimpleName() + ": Could not add Emerge Coin for charId " + charId, e);
			return false;
		}
	}

	public boolean addPointsByCharName(String charName, String accountName, int amount)
	{
		final int charId = getCharIdByName(charName);
		if (charId <= 0)
		{
			LOGGER.warning(getClass().getSimpleName() + ": Character not found: " + charName);
			return false;
		}
		return addPoints(charId, accountName, amount);
	}

	public boolean validateCharacterOwnership(int charId, String accountName)
	{
		if ((charId <= 0) || (accountName == null) || accountName.isEmpty())
		{
			return false;
		}

		try (Connection con = DatabaseFactory.getConnection();
			PreparedStatement st = con.prepareStatement(SELECT_CHAR_INFO))
		{
			st.setInt(1, charId);
			try (ResultSet rs = st.executeQuery())
			{
				return rs.next() && accountName.equalsIgnoreCase(rs.getString("account_name"));
			}
		}
		catch (SQLException e)
		{
			LOGGER.log(Level.WARNING, getClass().getSimpleName() + ": Could not validate ownership for charId " + charId, e);
			return false;
		}
	}

	public int getCharIdByName(String charName)
	{
		if ((charName == null) || charName.isEmpty())
		{
			return -1;
		}

		try (Connection con = DatabaseFactory.getConnection();
			PreparedStatement st = con.prepareStatement(SELECT_CHAR_BY_NAME))
		{
			st.setString(1, charName);
			try (ResultSet rs = st.executeQuery())
			{
				if (rs.next())
				{
					return rs.getInt("charId");
				}
			}
		}
		catch (SQLException e)
		{
			LOGGER.log(Level.WARNING, getClass().getSimpleName() + ": Could not resolve charId for " + charName, e);
		}
		return -1;
	}

	public boolean characterExists(int charId)
	{
		if (charId <= 0)
		{
			return false;
		}

		try (Connection con = DatabaseFactory.getConnection();
			PreparedStatement st = con.prepareStatement(SELECT_CHAR_INFO))
		{
			st.setInt(1, charId);
			try (ResultSet rs = st.executeQuery())
			{
				return rs.next();
			}
		}
		catch (SQLException e)
		{
			LOGGER.log(Level.WARNING, getClass().getSimpleName() + ": Could not check charId " + charId, e);
			return false;
		}
	}

	private void ensureWalletRow(int charId, String accountName, String charName)
	{
		try (Connection con = DatabaseFactory.getConnection())
		{
			ensureWalletRow(con, charId, accountName, charName);
		}
		catch (SQLException e)
		{
			LOGGER.log(Level.WARNING, getClass().getSimpleName() + ": Could not ensure wallet row for charId " + charId, e);
		}
	}

	private void ensureWalletRow(Connection con, int charId, String accountName, String charName) throws SQLException
	{
		try (PreparedStatement st = con.prepareStatement(ENSURE_WALLET))
		{
			st.setInt(1, charId);
			st.setString(2, accountName);
			st.setString(3, charName);
			st.executeUpdate();
		}
	}

	private String resolveCharName(int charId)
	{
		try (Connection con = DatabaseFactory.getConnection();
			PreparedStatement st = con.prepareStatement(SELECT_CHAR_INFO))
		{
			st.setInt(1, charId);
			try (ResultSet rs = st.executeQuery())
			{
				if (rs.next())
				{
					return rs.getString("char_name");
				}
			}
		}
		catch (SQLException e)
		{
			LOGGER.log(Level.WARNING, getClass().getSimpleName() + ": Could not resolve char name for charId " + charId, e);
		}
		return "";
	}

	private String resolveAccountName(int charId)
	{
		try (Connection con = DatabaseFactory.getConnection();
			PreparedStatement st = con.prepareStatement(SELECT_CHAR_INFO))
		{
			st.setInt(1, charId);
			try (ResultSet rs = st.executeQuery())
			{
				if (rs.next())
				{
					return rs.getString("account_name");
				}
			}
		}
		catch (SQLException e)
		{
			LOGGER.log(Level.WARNING, getClass().getSimpleName() + ": Could not resolve account name for charId " + charId, e);
		}
		return "";
	}

	private static String normalize(String value)
	{
		return (value != null) ? value : "";
	}

	private static int parsePositivePoints(String value)
	{
		if ((value == null) || value.isEmpty())
		{
			return 0;
		}

		try
		{
			final long parsed = Long.parseLong(value.trim());
			if (parsed <= 0)
			{
				return 0;
			}
			return (parsed > Integer.MAX_VALUE) ? Integer.MAX_VALUE : (int) parsed;
		}
		catch (NumberFormatException e)
		{
			return 0;
		}
	}

	private static long parsePositiveLong(String value)
	{
		if ((value == null) || value.isEmpty())
		{
			return 0L;
		}

		try
		{
			final long parsed = Long.parseLong(value.trim());
			return Math.max(parsed, 0L);
		}
		catch (NumberFormatException e)
		{
			return 0L;
		}
	}

	private static long clampUnsignedInt(long value)
	{
		if (value <= 0)
		{
			return 0L;
		}
		return Math.min(value, 0xFFFFFFFFL);
	}

	public static CharacterPremiumPointsManager getInstance()
	{
		return SingletonHolder.INSTANCE;
	}

	private static class SingletonHolder
	{
		protected static final CharacterPremiumPointsManager INSTANCE = new CharacterPremiumPointsManager();
	}
}
