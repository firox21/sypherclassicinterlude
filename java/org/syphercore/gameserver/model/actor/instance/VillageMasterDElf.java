package org.syphercore.gameserver.model.actor.instance;

import org.syphercore.gameserver.enums.ClassId;
import org.syphercore.gameserver.enums.Race;
import org.syphercore.gameserver.model.actor.templates.NpcTemplate;

public class VillageMasterDElf extends VillageMaster
{
	/**
	 * Creates a village master.
	 * @param template the village master NPC template
	 */
	public VillageMasterDElf(NpcTemplate template)
	{
		super(template);
	}
	
	@Override
	protected final boolean checkVillageMasterRace(ClassId pClass)
	{
		if (pClass == null)
		{
			return false;
		}
		return pClass.getRace() == Race.DARK_ELF;
	}
}