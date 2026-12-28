package org.syphercore.gameserver.data.xml;

import java.io.File;
import java.util.HashMap;
import java.util.Map;
import java.util.logging.Logger;

import org.w3c.dom.Document;
import org.w3c.dom.NamedNodeMap;
import org.w3c.dom.Node;

import org.syphercore.Config;
import org.syphercore.commons.util.IXmlReader;
import org.syphercore.gameserver.model.vip.VipInfo;

public class VipData implements IXmlReader
{
	private static final Logger LOGGER = Logger.getLogger(VipData.class.getName());
	
	private final Map<Byte, VipInfo> _vipTiers = new HashMap<>();
	
	protected VipData()
	{
		load();
	}
	
	@Override
	public void load()
	{
		if (!Config.VIP_SYSTEM_ENABLED)
		{
			return;
		}
		_vipTiers.clear();
		parseDatapackFile("data/Vip.xml");
		LOGGER.info(getClass().getSimpleName() + ": Loaded " + _vipTiers.size() + " vips.");
	}
	
	@Override
	public void parseDocument(Document doc, File f)
	{
		for (Node n = doc.getFirstChild(); n != null; n = n.getNextSibling())
		{
			if ("list".equalsIgnoreCase(n.getNodeName()))
			{
				VIP_FILE: for (Node d = n.getFirstChild(); d != null; d = d.getNextSibling())
				{
					if ("vip".equalsIgnoreCase(d.getNodeName()))
					{
						final NamedNodeMap attrs = d.getAttributes();
						Node att;
						byte tier = -1;
						int required = -1;
						int lose = -1;
						
						att = attrs.getNamedItem("tier");
						if (att == null)
						{
							LOGGER.severe(getClass().getSimpleName() + ": Missing tier for vip, skipping");
							continue;
						}
						tier = Byte.parseByte(att.getNodeValue());
						
						att = attrs.getNamedItem("points-required");
						if (att == null)
						{
							LOGGER.severe(getClass().getSimpleName() + ": Missing points-required for vip: " + tier + ", skipping");
							continue;
						}
						required = Integer.parseInt(att.getNodeValue());
						
						att = attrs.getNamedItem("points-lose");
						if (att == null)
						{
							LOGGER.severe(getClass().getSimpleName() + ": Missing points-lose for vip: " + tier + ", skipping");
							continue;
						}
						lose = Integer.parseInt(att.getNodeValue());
						
						final VipInfo vipInfo = new VipInfo(tier, required, lose);
						for (Node c = d.getFirstChild(); c != null; c = c.getNextSibling())
						{
							if ("bonus".equalsIgnoreCase(c.getNodeName()))
							{
								final int skill = Integer.parseInt(c.getAttributes().getNamedItem("skill").getNodeValue());
								final float silverChance = Float.parseFloat(c.getAttributes().getNamedItem("silverChance").getNodeValue());
								final float goldChance = Float.parseFloat(c.getAttributes().getNamedItem("goldChance").getNodeValue());
								try
								{
									vipInfo.setSkill(skill);
									vipInfo.setSilverCoinChance(silverChance);
									vipInfo.setGoldCoinChance(goldChance);
								}
								catch (Exception e)
								{
									LOGGER.severe(getClass().getSimpleName() + ": Error in bonus parameter for vip: " + tier + ", skipping");
									continue VIP_FILE;
								}
							}
						}
						_vipTiers.put(tier, vipInfo);
					}
				}
			}
		}
	}
	
	/**
	 * Gets the single instance of VipData.
	 * @return single instance of VipData
	 */
	public static VipData getInstance()
	{
		return SingletonHolder.INSTANCE;
	}
	
	/**
	 * The Class SingletonHolder.
	 */
	private static class SingletonHolder
	{
		protected static final VipData INSTANCE = new VipData();
	}
	
	public int getSkillId(byte tier)
	{
		return _vipTiers.get(tier).getSkill();
	}
	
	public Map<Byte, VipInfo> getVipTiers()
	{
		return _vipTiers;
	}
}
