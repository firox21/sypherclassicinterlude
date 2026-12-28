package org.syphercore.gameserver.data.xml.emerge;

import java.io.File;
import java.util.HashSet;
import java.util.Set;
import java.util.logging.Logger;

import org.w3c.dom.Document;
import org.w3c.dom.NamedNodeMap;
import org.w3c.dom.Node;

import org.syphercore.commons.util.IXmlReader;
import org.syphercore.gameserver.model.Location;

/**
 * @date April 2, 2026
 */
public class ManagerTeleportsData implements IXmlReader {
	private static final Logger LOGGER = Logger.getLogger(ManagerTeleportsData.class.getName());

	private final Set<ManagerTeleportData> _teleportList = new HashSet<>();

	protected ManagerTeleportsData() {
		load();
	}

	public @Override synchronized void load() {
		_teleportList.clear();
		parseDatapackFile("data/ManagerTeleports.xml");
		LOGGER.info(getClass().getSimpleName() + ": Loaded " + _teleportList.size() + " teleport(s).");
	}

	public @Override void parseDocument(final Document doc, final File f) {
		for (Node n = doc.getFirstChild(); n != null; n = n.getNextSibling()) {
			if ("list".equals(n.getNodeName())) {
				for (Node d = n.getFirstChild(); d != null; d = d.getNextSibling()) {
					if ("teleport".equals(d.getNodeName())) {
						final NamedNodeMap attrs = d.getAttributes();
						final int id = parseInteger(attrs, "id");
						final String name = parseString(attrs, "name");
						final int x = parseInteger(attrs, "x");
						final int y = parseInteger(attrs, "y");
						final int z = parseInteger(attrs, "z");
						final int priceId = parseInteger(attrs, "priceId", 57);
						final long price = parseLong(attrs, "price", 0L);
						_teleportList.add(new ManagerTeleportData(id, name, new Location(x, y, z), priceId, price));
					}
				}
			}
		}
	}

	public final Set<ManagerTeleportData> getTeleportList() {
		return _teleportList;
	}

	public final ManagerTeleportData getTeleportById(final int id) {
		return _teleportList.stream().filter(t -> t.id() == id).findFirst().orElse(null);
	}

	public static record ManagerTeleportData(int id, String name, Location loc, int priceId, long price) {
	}

	public static final ManagerTeleportsData getInstance() {
		return SingletonHolder.INSTANCE;
	}

	private static final class SingletonHolder {
		protected static final ManagerTeleportsData INSTANCE = new ManagerTeleportsData();
	}
}