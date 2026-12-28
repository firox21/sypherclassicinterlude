package org.syphercore.gameserver.model.actor.instance;

import org.syphercore.gameserver.model.actor.templates.NpcTemplate;

/**
 * Territory ward placeholder.
 * Interlude packs sometimes ship these templates even if Territory War isn't used.
 */
public class TerritoryWard extends TerrainObject
{
	public TerritoryWard(NpcTemplate template)
	{
		super(template);
	}
}

