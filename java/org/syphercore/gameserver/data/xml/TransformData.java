package org.syphercore.gameserver.data.xml;

import java.io.File;
import java.lang.reflect.InvocationTargetException;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Logger;

import org.w3c.dom.Document;
import org.w3c.dom.NamedNodeMap;
import org.w3c.dom.Node;

import org.syphercore.commons.util.IXmlReader;
import org.syphercore.gameserver.model.StatSet;
import org.syphercore.gameserver.model.actor.transform.Transform;
import org.syphercore.gameserver.model.actor.transform.TransformLevelData;
import org.syphercore.gameserver.model.actor.transform.TransformTemplate;
import org.syphercore.gameserver.model.effects.AbstractEffect;
import org.syphercore.gameserver.model.skill.AbnormalType;
import org.syphercore.gameserver.model.skill.EffectScope;
import org.syphercore.gameserver.model.skill.Skill;
import org.syphercore.gameserver.model.holders.AdditionalItemHolder;
import org.syphercore.gameserver.model.holders.AdditionalSkillHolder;
import org.syphercore.gameserver.model.holders.SkillHolder;

/**
 * Transformation data.
 */
public class TransformData implements IXmlReader
{
	private static final Logger LOGGER = Logger.getLogger(TransformData.class.getName());
	
	private final Map<Integer, Transform> _transformData = new ConcurrentHashMap<>();
	
	protected TransformData()
	{
		load();
	}
	
	@Override
	public synchronized void load()
	{
		_transformData.clear();
		parseDatapackDirectory("data/stats/transformations", false);
		LOGGER.info(getClass().getSimpleName() + ": Loaded " + _transformData.size() + " transform templates.");
	}
	
	@Override
	public void parseDocument(Document doc, File f)
	{
		for (Node n = doc.getFirstChild(); n != null; n = n.getNextSibling())
		{
			if ("list".equalsIgnoreCase(n.getNodeName()))
			{
				for (Node d = n.getFirstChild(); d != null; d = d.getNextSibling())
				{
					if ("transform".equalsIgnoreCase(d.getNodeName()))
					{
						NamedNodeMap attrs = d.getAttributes();
						final StatSet set = new StatSet();
						for (int i = 0; i < attrs.getLength(); i++)
						{
							final Node att = attrs.item(i);
							set.set(att.getNodeName(), att.getNodeValue());
						}
						final Transform transform = new Transform(set);
						for (Node cd = d.getFirstChild(); cd != null; cd = cd.getNextSibling())
						{
							final boolean isMale = "Male".equalsIgnoreCase(cd.getNodeName());
							if ("Male".equalsIgnoreCase(cd.getNodeName()) || "Female".equalsIgnoreCase(cd.getNodeName()))
							{
								TransformTemplate templateData = null;
								for (Node z = cd.getFirstChild(); z != null; z = z.getNextSibling())
								{
									switch (z.getNodeName())
									{
										case "common":
										{
											for (Node s = z.getFirstChild(); s != null; s = s.getNextSibling())
											{
												switch (s.getNodeName())
												{
													case "base":
													case "stats":
													case "defense":
													case "magicDefense":
													case "collision":
													case "moving":
													{
														attrs = s.getAttributes();
														for (int i = 0; i < attrs.getLength(); i++)
														{
															final Node att = attrs.item(i);
															set.set(att.getNodeName(), att.getNodeValue());
														}
														break;
													}
												}
											}
											templateData = new TransformTemplate(set);
											transform.setTemplate(isMale, templateData);
											break;
										}
										case "skills":
										{
											if (templateData == null)
											{
												templateData = new TransformTemplate(set);
												transform.setTemplate(isMale, templateData);
											}
											for (Node s = z.getFirstChild(); s != null; s = s.getNextSibling())
											{
												if ("skill".equals(s.getNodeName()))
												{
													attrs = s.getAttributes();
													final int skillId = parseInteger(attrs, "id");
													final int skillLevel = parseInteger(attrs, "level");
													templateData.addSkill(new SkillHolder(skillId, skillLevel));
												}
											}
											break;
										}
										case "actions":
										{
											if (templateData == null)
											{
												templateData = new TransformTemplate(set);
												transform.setTemplate(isMale, templateData);
											}
											set.set("actions", z.getTextContent());
											final int[] actions = set.getIntArray("actions", " ");
											templateData.setBasicActionList(actions);
											break;
										}
										case "additionalSkills":
										{
											if (templateData == null)
											{
												templateData = new TransformTemplate(set);
												transform.setTemplate(isMale, templateData);
											}
											for (Node s = z.getFirstChild(); s != null; s = s.getNextSibling())
											{
												if ("skill".equals(s.getNodeName()))
												{
													attrs = s.getAttributes();
													final int skillId = parseInteger(attrs, "id");
													final int skillLevel = parseInteger(attrs, "level");
													final int minLevel = parseInteger(attrs, "minLevel");
													templateData.addAdditionalSkill(new AdditionalSkillHolder(skillId, skillLevel, minLevel));
												}
											}
											break;
										}
										case "items":
										{
											if (templateData == null)
											{
												templateData = new TransformTemplate(set);
												transform.setTemplate(isMale, templateData);
											}
											for (Node s = z.getFirstChild(); s != null; s = s.getNextSibling())
											{
												if ("item".equals(s.getNodeName()))
												{
													attrs = s.getAttributes();
													final int itemId = parseInteger(attrs, "id");
													final boolean allowed = parseBoolean(attrs, "allowed");
													templateData.addAdditionalItem(new AdditionalItemHolder(itemId, allowed));
												}
											}
											break;
										}
										case "levels":
										{
											if (templateData == null)
											{
												templateData = new TransformTemplate(set);
												transform.setTemplate(isMale, templateData);
											}
											
											final StatSet levelsSet = new StatSet();
											for (Node s = z.getFirstChild(); s != null; s = s.getNextSibling())
											{
												if ("level".equals(s.getNodeName()))
												{
													attrs = s.getAttributes();
													for (int i = 0; i < attrs.getLength(); i++)
													{
														final Node att = attrs.item(i);
														levelsSet.set(att.getNodeName(), att.getNodeValue());
													}
												}
											}
											templateData.addLevelData(new TransformLevelData(levelsSet));
											break;
										}
									}
								}
							}
						}
						_transformData.put(transform.getId(), transform);
					}
				}
			}
		}
	}
	
	public Transform getTransform(int id)
	{
		return _transformData.get(id);
	}
	
	public boolean isRidingMountTransformationSkill(Skill skill)
	{
		if ((skill == null) || !skill.isTransformation() || (skill.getAbnormalType() != AbnormalType.TRANSFORM))
		{
			return false;
		}
		for (EffectScope scope : EffectScope.values())
		{
			final List<AbstractEffect> effects = skill.getEffects(scope);
			if ((effects == null) || effects.isEmpty())
			{
				continue;
			}
			for (AbstractEffect effect : effects)
			{
				final int transformId = extractTransformationTemplateId(effect);
				if (transformId > 0)
				{
					final Transform transform = getTransform(transformId);
					if ((transform != null) && transform.isRiding())
					{
						return true;
					}
				}
			}
		}
		return false;
	}
	
	private static int extractTransformationTemplateId(AbstractEffect effect)
	{
		try
		{
			final Object result = effect.getClass().getMethod("getFirstTransformationId").invoke(effect);
			if (result instanceof Integer)
			{
				return (Integer) result;
			}
		}
		catch (NoSuchMethodException | IllegalAccessException | InvocationTargetException e)
		{
			return 0;
		}
		return 0;
	}
	
	public static TransformData getInstance()
	{
		return SingletonHolder.INSTANCE;
	}
	
	private static class SingletonHolder
	{
		protected static final TransformData INSTANCE = new TransformData();
	}
}
