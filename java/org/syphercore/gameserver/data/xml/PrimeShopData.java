package org.syphercore.gameserver.data.xml;

import java.io.File;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Logger;

import org.w3c.dom.Document;
import org.w3c.dom.NamedNodeMap;
import org.w3c.dom.Node;

import org.syphercore.commons.util.IXmlReader;
import org.syphercore.gameserver.model.StatSet;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.item.ItemTemplate;
import org.syphercore.gameserver.model.primeshop.PrimeShopGroup;
import org.syphercore.gameserver.model.primeshop.PrimeShopItem;
import org.syphercore.gameserver.network.serverpackets.primeshop.ExBRProductInfo;

public class PrimeShopData implements IXmlReader
{
	private static final Logger LOGGER = Logger.getLogger(PrimeShopData.class.getName());
	private static final int VIP_GIFT_INIT_ID = 100000;
	
	private final Map<Integer, PrimeShopGroup> _primeItems = new LinkedHashMap<>();
	private final Map<Integer, PrimeShopGroup> _vipGifts = new LinkedHashMap<>(10);
	
	protected PrimeShopData()
	{
		load();
	}
	
	@Override
	public void load()
	{
		_primeItems.clear();
		_vipGifts.clear();
		parseDatapackFile("data/PrimeShop.xml");
		
		if (!_primeItems.isEmpty())
		{
			LOGGER.info(getClass().getSimpleName() + ": Loaded " + _primeItems.size() + " items.");
		}
		else
		{
			LOGGER.info(getClass().getSimpleName() + ": System is disabled.");
		}
	}
	
	@Override
	public void parseDocument(Document doc, File f)
	{
		for (Node n = doc.getFirstChild(); n != null; n = n.getNextSibling())
		{
			if ("list".equalsIgnoreCase(n.getNodeName()))
			{
				final NamedNodeMap at = n.getAttributes();
				final Node attribute = at.getNamedItem("enabled");
				if ((attribute != null) && Boolean.parseBoolean(attribute.getNodeValue()))
				{
					for (Node d = n.getFirstChild(); d != null; d = d.getNextSibling())
					{
						if ("item".equalsIgnoreCase(d.getNodeName()))
						{
							NamedNodeMap attrs = d.getAttributes();
							Node att;
							final StatSet set = new StatSet();
							for (int i = 0; i < attrs.getLength(); i++)
							{
								att = attrs.item(i);
								set.set(att.getNodeName(), att.getNodeValue());
							}
							
							final List<PrimeShopItem> items = new ArrayList<>();
							boolean skipGroup = false;
							for (Node b = d.getFirstChild(); b != null; b = b.getNextSibling())
							{
								if ("item".equalsIgnoreCase(b.getNodeName()))
								{
									attrs = b.getAttributes();
									
									final int itemId = parseInteger(attrs, "itemId");
									final int count = parseInteger(attrs, "count");
									final ItemTemplate item = ItemData.getInstance().getTemplate(itemId);
									if (item == null)
									{
										LOGGER.warning(getClass().getSimpleName() + ": Skipping Prime Shop entry brId " + set.getInt("id") + " - item template not found for itemId " + itemId);
										skipGroup = true;
										break;
									}
									
									items.add(new PrimeShopItem(itemId, count, item.getWeight(), item.isTradeable() ? 1 : 0));
								}
							}
							if (skipGroup || items.isEmpty())
							{
								continue;
							}
							PrimeShopGroup group = new PrimeShopGroup(set, items);
							if (group.isVipGift())
							{
								_vipGifts.put(set.getInt("id"), group);
							}
							else
							{
								_primeItems.put(set.getInt("id"), group);
							}
						}
					}
				}
			}
		}
	}
	
	public void showProductInfo(Player player, int brId)
	{
		final PrimeShopGroup item = _primeItems.get(brId);
		if ((player == null) || (item == null))
		{
			return;
		}
		
		player.reloadPrimePoints();
		player.sendPacket(new ExBRProductInfo(item, player));
	}
	
	public PrimeShopGroup getItem(int brId)
	{
		PrimeShopGroup item = _primeItems.get(brId);
		if (item == null)
		{
			item = _vipGifts.get(brId);
		}
		return item;
	}
	
	public Map<Integer, PrimeShopGroup> getPrimeItems()
	{
		return _primeItems;
	}
	
	public static PrimeShopData getInstance()
	{
		return SingletonHolder.INSTANCE;
	}
	
	private static class SingletonHolder
	{
		protected static final PrimeShopData INSTANCE = new PrimeShopData();
	}
	
	public PrimeShopGroup getVipGiftOfTier(byte tier)
	{
		return _vipGifts.get(VIP_GIFT_INIT_ID + tier);
	}
}
