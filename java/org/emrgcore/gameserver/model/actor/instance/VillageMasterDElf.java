package org.emrgcore.gameserver.model.actor.instance;

import org.emrgcore.gameserver.enums.ClassId;
import org.emrgcore.gameserver.enums.Race;
import org.emrgcore.gameserver.model.actor.templates.NpcTemplate;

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