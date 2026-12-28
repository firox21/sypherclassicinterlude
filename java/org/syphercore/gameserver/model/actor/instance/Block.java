package org.syphercore.gameserver.model.actor.instance;

import org.syphercore.gameserver.model.actor.templates.NpcTemplate;

/**
 * Non-interactive NPC used as a world/instance blocker.
 */
public class Block extends TerrainObject
{
	public Block(NpcTemplate template)
	{
		super(template);
	}
}

