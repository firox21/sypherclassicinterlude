package org.syphercore.gameserver.data.xml;

import java.io.File;
import java.util.HashMap;
import java.util.Map;
import java.util.logging.Logger;

import org.w3c.dom.Document;
import org.w3c.dom.NamedNodeMap;
import org.w3c.dom.Node;

import org.syphercore.commons.util.IXmlReader;

/**
 * Per-quest rate multipliers for L2 Emerge Eclipse launch.
 */
public class CustomQuestRateData implements IXmlReader
{
	private static final Logger LOGGER = Logger.getLogger(CustomQuestRateData.class.getName());
	
	private static final float DEFAULT_RATE = 1f;
	private static final String HALISHA_MARKS_KEY = "halisha_marks";
	
	private final Map<Integer, Float> _ratesByQuestId = new HashMap<>();
	private final Map<String, Float> _ratesByKey = new HashMap<>();
	
	protected CustomQuestRateData()
	{
		load();
	}
	
	@Override
	public void load()
	{
		_ratesByQuestId.clear();
		_ratesByKey.clear();
		parseDatapackFile("config/CustomQuestRates.xml");
	}
	
	@Override
	public void parseDocument(Document doc, File f)
	{
		for (Node n = doc.getFirstChild(); n != null; n = n.getNextSibling())
		{
			if ("list".equals(n.getNodeName()))
			{
				for (Node d = n.getFirstChild(); d != null; d = d.getNextSibling())
				{
					if ("quest".equals(d.getNodeName()))
					{
						final NamedNodeMap attrs = d.getAttributes();
						final String idAttr = parseString(attrs, "id");
						final String nameAttr = parseString(attrs, "name");
						final float rate = parseFloat(attrs, "rate", DEFAULT_RATE);
						if ((idAttr == null) || idAttr.isEmpty())
						{
							LOGGER.warning(getClass().getSimpleName() + ": Skipping quest entry with missing id" + ((nameAttr != null) && !nameAttr.isEmpty() ? " (name=\"" + nameAttr + "\")" : "") + " in CustomQuestRates.xml");
							continue;
						}
						if (rate <= 0)
						{
							LOGGER.warning(getClass().getSimpleName() + ": Invalid rate for quest id \"" + idAttr + "\" in CustomQuestRates.xml, using default " + DEFAULT_RATE);
						}
						final float effectiveRate = rate > 0 ? rate : DEFAULT_RATE;
						if (HALISHA_MARKS_KEY.equalsIgnoreCase(idAttr))
						{
							_ratesByKey.put(HALISHA_MARKS_KEY, effectiveRate);
						}
						else
						{
							try
							{
								_ratesByQuestId.put(Integer.parseInt(idAttr), effectiveRate);
							}
							catch (NumberFormatException e)
							{
								LOGGER.warning(getClass().getSimpleName() + ": Invalid quest id \"" + idAttr + "\" in CustomQuestRates.xml");
							}
						}
					}
				}
			}
		}
		
		LOGGER.info(getClass().getSimpleName() + ": Loaded " + (_ratesByQuestId.size() + _ratesByKey.size()) + " custom quest rate entries.");
	}
	
	/**
	 * @param questId quest identifier
	 * @return configured multiplier, or {@code 1} when not listed
	 */
	public float getRate(int questId)
	{
		return _ratesByQuestId.getOrDefault(questId, DEFAULT_RATE);
	}
	
	/**
	 * @return configured multiplier for 3rd class Halisha mark drops
	 */
	public float getHalishaMarksRate()
	{
		return _ratesByKey.getOrDefault(HALISHA_MARKS_KEY, DEFAULT_RATE);
	}
	
	public static CustomQuestRateData getInstance()
	{
		return SingletonHolder.INSTANCE;
	}
	
	private static class SingletonHolder
	{
		protected static final CustomQuestRateData INSTANCE = new CustomQuestRateData();
	}
}
