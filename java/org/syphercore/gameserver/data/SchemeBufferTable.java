package org.syphercore.gameserver.data;

import java.io.File;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Logger;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;

import org.w3c.dom.Document;
import org.w3c.dom.NamedNodeMap;
import org.w3c.dom.Node;

import org.syphercore.Config;
import org.syphercore.commons.database.DatabaseFactory;
import org.syphercore.gameserver.model.holders.BuffSkillHolder;

/**
 * This class loads available skills and stores players' buff schemes into _schemesTable.
 */
public class SchemeBufferTable {
	private static final Logger LOGGER = Logger.getLogger(SchemeBufferTable.class.getName());

	private static final String LOAD_SCHEMES = "SELECT * FROM buffer_schemes";
	private static final String DELETE_SCHEMES = "TRUNCATE TABLE buffer_schemes";
	private static final String INSERT_SCHEME = "REPLACE INTO buffer_schemes (object_id, scheme_name, skills) VALUES (?,?,?)";

	private final Map<Integer, Map<String, List<Integer>>> _schemesTable = new ConcurrentHashMap<>();
	private final Map<Integer, BuffSkillHolder> _availableBuffs = new LinkedHashMap<>();
	private final Map<Integer, List<Integer>> _presetsTable = new LinkedHashMap<>();

	public SchemeBufferTable() {
		load();
		loadSchemes();
	}

	public void load() {
		try {
			if (_presetsTable.isEmpty())
				_presetsTable.clear();
			if (_availableBuffs.isEmpty())
				_availableBuffs.clear();
			final DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
			final DocumentBuilder db = dbf.newDocumentBuilder();
			final Document doc = db.parse(new File("./data/SchemeBufferSkills.xml"));
			final Node n = doc.getFirstChild();
			for (Node d = n.getFirstChild(); d != null; d = d.getNextSibling()) {
				if (d.getNodeName().equalsIgnoreCase("preset")) {
					final int presetId = Integer.parseInt(d.getAttributes().getNamedItem("id").getNodeValue());
					final List<Integer> presetSkills = new LinkedList<>();
					for (Node c = d.getFirstChild(); c != null; c = c.getNextSibling()) {
						if (!c.getNodeName().equalsIgnoreCase("buff")) {
							continue;
						}
						presetSkills.add(Integer.parseInt(c.getAttributes().getNamedItem("id").getNodeValue()));
					}
					_presetsTable.put(presetId, presetSkills);
					continue;
				}
				if (!d.getNodeName().equalsIgnoreCase("category")) 
					continue;
				final NamedNodeMap categoryAttrs = d.getAttributes();
				final String category = categoryAttrs.getNamedItem("type").getNodeValue();
				final Node categoryTimeNode = categoryAttrs.getNamedItem("abnormalTime");
				final int categoryAbnormalTime = (categoryTimeNode != null) ? Integer.parseInt(categoryTimeNode.getNodeValue()) : 0;
				for (Node c = d.getFirstChild(); c != null; c = c.getNextSibling()) {
					if (!c.getNodeName().equalsIgnoreCase("buff")) 
						continue;
					final NamedNodeMap attrs = c.getAttributes();
					final int skillId = Integer.parseInt(attrs.getNamedItem("id").getNodeValue());
					final Node buffTimeNode = attrs.getNamedItem("abnormalTime");
					final int bufferAbnormalTime = (buffTimeNode != null) ? Integer.parseInt(buffTimeNode.getNodeValue()) : categoryAbnormalTime;
					_availableBuffs.put(skillId, new BuffSkillHolder(skillId, Integer.parseInt(attrs.getNamedItem("level").getNodeValue()), Integer.parseInt(attrs.getNamedItem("price").getNodeValue()), category, attrs.getNamedItem("desc").getNodeValue(), bufferAbnormalTime));
				}
			}
			LOGGER.info("SchemeBufferTable: Loaded " + _presetsTable.size() + " presets.");
		} catch (final Exception e) {
			LOGGER.warning("SchemeBufferTable: Failed to load buff info : " + e);
		}
	}

	public void loadSchemes() {
		int count = 0;
		try(final Connection con = DatabaseFactory.getConnection();
			final PreparedStatement st = con.prepareStatement(LOAD_SCHEMES);
			final ResultSet rs = st.executeQuery()) {
			while (rs.next()) {
				final int objectId = rs.getInt("object_id");
				final String schemeName = rs.getString("scheme_name");
				final String[] skills = rs.getString("skills").split(",");
				final List<Integer> schemeList = new ArrayList<>();
				for (final String skill : skills) {
					// Don't feed the skills list if the list is empty.
					if (skill.isEmpty())
						break;
					final Integer skillId = Integer.parseInt(skill);
					if (_availableBuffs.containsKey(skillId)) {
						schemeList.add(skillId);
					}
				}
				setScheme(objectId, schemeName, schemeList);
				count++;
			}
		} catch (final Exception e) {
			LOGGER.warning("SchemeBufferTable: Failed to load buff schemes: " + e);
		}
		LOGGER.info("SchemeBufferTable: Loaded " + count + " players schemes and " + _availableBuffs.size() + " available buffs.");
	}

	public void saveSchemes() {
		try(final Connection con = DatabaseFactory.getConnection()) {
			// Delete all entries from database.
			try(final PreparedStatement st = con.prepareStatement(DELETE_SCHEMES)) {
				st.execute();
			}
			// Save _schemesTable content.
			try(final PreparedStatement st = con.prepareStatement(INSERT_SCHEME)) {
				for (final Entry<Integer, Map<String, List<Integer>>> player : _schemesTable.entrySet()) {
					for (final Entry<String, List<Integer>> scheme : player.getValue().entrySet()) {
						// Build a String composed of skill ids seperated by a ",".
						final StringBuilder sb = new StringBuilder();
						for (final int skillId : scheme.getValue()) {
							sb.append(skillId + ",");
						}
						// Delete the last "," : must be called only if there is something to delete !
						if (sb.length() > 0) {
							sb.setLength(sb.length() - 1);
						}
						st.setInt(1, player.getKey());
						st.setString(2, scheme.getKey());
						st.setString(3, sb.toString());
						st.addBatch();
					}
				}
				st.executeBatch();
			}
		} catch (final Exception e) {
			LOGGER.warning("BufferTableScheme: Error while saving schemes : " + e);
		}
	}

	public void setScheme(final int playerId, final String schemeName, final List<Integer> list) {
		if (!_schemesTable.containsKey(playerId)) {
			_schemesTable.put(playerId, new TreeMap<>(String.CASE_INSENSITIVE_ORDER));
		}
		else {
			final Map<String, List<Integer>> map = _schemesTable.get(playerId);
			if ((map.size() >= Config.BUFFER_MAX_SCHEMES) && !map.containsKey(schemeName)) {
				return;
			}
		}
		_schemesTable.get(playerId).put(schemeName, list);
	}

	public boolean deleteScheme(final int playerId, final String schemeName) {
		final Map<String, List<Integer>> map = _schemesTable.get(playerId);
		if (map == null) {
			return false;
		}
		final boolean removed = map.remove(schemeName) != null;
		if (map.isEmpty()) {
			_schemesTable.remove(playerId);
		}
		return removed;
	}

	/**
	 * @param playerId : The player objectId to check.
	 * @return the list of schemes for a given player.
	 */
	public final Map<String, List<Integer>> getPlayerSchemes(final int playerId) {
		return _schemesTable.get(playerId);
	}

	/**
	 * @param playerId : The player objectId to check.
	 * @param schemeName : The scheme name to check.
	 * @return the List holding skills for the given scheme name and player, or null (if scheme or player isn't registered).
	 */
	public final List<Integer> getScheme(final int playerId, final String schemeName) {
		if (_schemesTable.get(playerId) == null || _schemesTable.get(playerId).get(schemeName) == null)
			return Collections.emptyList();
		return _schemesTable.get(playerId).get(schemeName);
	}

	/**
	 * @param playerId : The player objectId to check.
	 * @param schemeName : The scheme name to check.
	 * @param skillId : The skill id to check.
	 * @return true if the skill is already registered on the scheme, or false otherwise.
	 */
	public final boolean getSchemeContainsSkill(final int playerId, final String schemeName, final int skillId) {
		final List<Integer> skills = getScheme(playerId, schemeName);
		if (skills.isEmpty())
			return false;
		for (final int id : skills) {
			if (id == skillId)
				return true;
		}
		return false;
	}

	/**
	 * @param groupType : The type of skills to return.
	 * @return a list of skills ids based on the given groupType.
	 */
	public final List<Integer> getSkillsIdsByType(final String groupType) {
		final List<Integer> skills = new ArrayList<>();
		for (final BuffSkillHolder skill : _availableBuffs.values()) {
			if (skill.getType().equalsIgnoreCase(groupType)) {
				skills.add(skill.getId());
			}
		}
		return skills;
	}

	/**
	 * @return a list of all buff types available.
	 */
	public final List<String> getSkillTypes() {
		final List<String> skillTypes = new ArrayList<>();
		for (final BuffSkillHolder skill : _availableBuffs.values()) {
			if (!skillTypes.contains(skill.getType())) {
				skillTypes.add(skill.getType());
			}
		}
		return skillTypes;
	}

	public final BuffSkillHolder getAvailableBuff(final int skillId) {
		return _availableBuffs.get(skillId);
	}

	/**
	 * @param presetId : The preset id to retrieve.
	 * @return the list of skill IDs for the given preset, or an empty list if not found.
	 */
	public final List<Integer> getPreset(final int presetId) {
		final List<Integer> preset = _presetsTable.get(presetId);
		return preset != null ? preset : Collections.emptyList();
	}

	/**
	 * @return the map of all presets.
	 */
	public final Map<Integer, List<Integer>> getPresets() {
		return _presetsTable;
	}

	public static final SchemeBufferTable getInstance() {
		return SingletonHolder.INSTANCE;
	}

	private static final class SingletonHolder {
		protected static final SchemeBufferTable INSTANCE = new SchemeBufferTable();
	}
}