package org.syphercore.gameserver.model.variables;

import java.util.HashMap;
import java.util.Map;

/**
 * @date April 3, 2026
 */
public class PlayerQuickVars {
	private final Map<String, Object> quickVars = new HashMap<>();

	public void set(final String key, final Object value) {
		quickVars.put(key, value);
	}

	public final Object get(final String key) {
		return quickVars.get(key);
	}

	public final int getInt(final String key) {
		final Object value = quickVars.get(key);
		return value instanceof Integer ? (Integer) value : 0;
	}

	public final boolean getBoolean(final String key) {
		final Object value = quickVars.get(key);
		return value instanceof Boolean ? (Boolean) value : false;
	}

	public final String getString(final String key) {
		final Object value = quickVars.get(key);
		return value instanceof String ? (String) value : null;
	}

	public final long getLong(final String key) {
		final Object value = quickVars.get(key);
		return value instanceof Long ? (Long) value : 0L;
	}
	
	public final Object getObject(final String key) {
		return quickVars.get(key);
	}

	public void setInt(final String key, final Object value) {
		quickVars.put(key, value);
	}
	
	public void delete(final String key) {
		quickVars.remove(key);
	}
}