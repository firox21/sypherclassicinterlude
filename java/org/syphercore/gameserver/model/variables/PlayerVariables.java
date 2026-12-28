package org.syphercore.gameserver.model.variables;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Map.Entry;
import java.util.logging.Level;
import java.util.logging.Logger;

import org.syphercore.commons.database.DatabaseFactory;

public class PlayerVariables extends AbstractVariables {
	private static final Logger LOGGER = Logger.getLogger(PlayerVariables.class.getName());

	// SQL Queries.
	private static final String SELECT_QUERY = "SELECT * FROM character_variables WHERE charId = ?";
	private static final String DELETE_QUERY = "DELETE FROM character_variables WHERE charId = ?";
	private static final String INSERT_QUERY = "INSERT INTO character_variables (charId, var, val) VALUES (?, ?, ?)";

	// Public variable names.
	public static final String INSTANCE_ORIGIN = "INSTANCE_ORIGIN";
	public static final String INSTANCE_RESTORE = "INSTANCE_RESTORE";
	public static final String RESTORE_LOCATION = "RESTORE_LOCATION";
	public static final String HAIR_ACCESSORY_VARIABLE_NAME = "HAIR_ACCESSORY_ENABLED";
	public static final String WORLD_CHAT_VARIABLE_NAME = "WORLD_CHAT_USED";
	public static final String VITALITY_ITEMS_USED_VARIABLE_NAME = "VITALITY_ITEMS_USED";
	public static final String UI_KEY_MAPPING = "UI_KEY_MAPPING";
	public static final String ATTENDANCE_DATE = "ATTENDANCE_DATE";
	public static final String ATTENDANCE_INDEX = "ATTENDANCE_INDEX";
	public static final String ABILITY_POINTS_MAIN_CLASS = "ABILITY_POINTS";
	public static final String ABILITY_POINTS_DUAL_CLASS = "ABILITY_POINTS_DUAL_CLASS";
	public static final String ABILITY_POINTS_USED_MAIN_CLASS = "ABILITY_POINTS_USED";
	public static final String ABILITY_POINTS_USED_DUAL_CLASS = "ABILITY_POINTS_DUAL_CLASS_USED";
	public static final String REVELATION_SKILL_1_MAIN_CLASS = "RevelationSkill1";
	public static final String REVELATION_SKILL_2_MAIN_CLASS = "RevelationSkill2";
	public static final String REVELATION_SKILL_1_DUAL_CLASS = "DualclassRevelationSkill1";
	public static final String REVELATION_SKILL_2_DUAL_CLASS = "DualclassRevelationSkill2";
	public static final String LAST_PLEDGE_REPUTATION_LEVEL = "LAST_PLEDGE_REPUTATION_LEVEL";
	public static final String FORTUNE_TELLING_VARIABLE = "FortuneTelling";
	public static final String FORTUNE_TELLING_BLACK_CAT_VARIABLE = "FortuneTellingBlackCat";
	public static final String DELUSION_RETURN = "DELUSION_RETURN";
	public static final String AUTO_USE_SETTINGS = "AUTO_USE_SETTINGS";
	public static final String AUTO_USE_ACTIONS = "AUTO_USE_ACTIONS";
	public static final String AUTO_USE_BUFFS = "AUTO_USE_BUFFS";
	public static final String AUTO_USE_SKILLS = "AUTO_USE_SKILLS";
	public static final String AUTO_USE_ITEMS = "AUTO_USE_ITEMS";
	public static final String AUTO_USE_POTION = "AUTO_USE_POTION";
	public static final String AUTO_POTION_SETTINGS = "AUTO_POTION_SETTINGS";
	public static final String AUTO_POTION_EXCLUDED_ITEMS = "AUTO_POTION_EXCLUDED_ITEMS";
	public static final String NEWBIE_SHOTS = "NEWBIE_SHOTS";
	// public static final String NEWBIE_SHOTS_RECEIVED = "NEWBIE_SHOTS_RECEIVED";
	public static final String VIP_POINTS = "VipPoints";
	public static final String VIP_EXPIRATION = "VipExpiration";
	public static final String PREMIUM_LAST_CHAR_RENAME = "PREMIUM_LAST_CHAR_RENAME";
	public static final String SUB_SWAP_AWAIT_RELOG = "SUB_SWAP_AWAIT_RELOG";
	public static final String SEX_CHANGE_AWAIT_RELOG = "SEX_CHANGE_AWAIT_RELOG";

	private final int _objectId;

	public PlayerVariables(final int objectId) {
		_objectId = objectId;
		restoreMe();
	}

	public @Override final boolean restoreMe() {
		// Restore previous variables.
		try(final Connection con = DatabaseFactory.getConnection(); final PreparedStatement st = con.prepareStatement(SELECT_QUERY)) {
			st.setInt(1, _objectId);
			try(final ResultSet rset = st.executeQuery()) {
				while (rset.next()) {
					set(rset.getString("var"), rset.getString("val"));
				}
			}
		} catch (final SQLException e) {
			LOGGER.log(Level.WARNING, getClass().getSimpleName() + ": Couldn't restore variables for: " + _objectId, e);
			return false;
		} finally {
			compareAndSetChanges(true, false);
		}
		return true;
	}

	public @Override final boolean storeMe() {
		// No changes, nothing to store.
		if (!hasChanges())
			return false;

		try(final Connection con = DatabaseFactory.getConnection()) {
			// Clear previous entries.
			try(final PreparedStatement st = con.prepareStatement(DELETE_QUERY)) {
				st.setInt(1, _objectId);
				st.execute();
			}

			// Insert all variables.
			try(final PreparedStatement st = con.prepareStatement(INSERT_QUERY)) {
				st.setInt(1, _objectId);
				for (final Entry<String, Object> entry : getSet().entrySet()) {
					st.setString(2, entry.getKey());
					st.setString(3, String.valueOf(entry.getValue()));
					st.addBatch();
				}
				st.executeBatch();
			}
		} catch (final SQLException e) {
			LOGGER.log(Level.WARNING, getClass().getSimpleName() + ": Couldn't update variables for: " + _objectId, e);
			return false;
		} finally {
			compareAndSetChanges(true, false);
		}
		return true;
	}

	public @Override final boolean deleteMe() {
		try(final Connection con = DatabaseFactory.getConnection()) {
			// Clear previous entries.
			try(final PreparedStatement st = con.prepareStatement(DELETE_QUERY)) {
				st.setInt(1, _objectId);
				st.execute();
			}
			// Clear all entries
			getSet().clear();
		} catch (final Exception e) {
			LOGGER.log(Level.WARNING, getClass().getSimpleName() + ": Couldn't delete variables for: " + _objectId, e);
			return false;
		}
		return true;
	}
}