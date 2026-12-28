package org.syphercore.gameserver.model.actor.instance;

import org.syphercore.gameserver.model.actor.templates.NpcTemplate;

/**
 * Quest-related guard NPC.
 * Kept as a dedicated type because some datapacks reference it directly.
 */
public class QuestGuard extends Guard
{
	public QuestGuard(NpcTemplate template)
	{
		super(template);
	}
}

