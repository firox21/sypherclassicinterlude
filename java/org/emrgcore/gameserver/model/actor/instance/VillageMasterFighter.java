package org.emrgcore.gameserver.model.actor.instance;

import org.emrgcore.gameserver.data.xml.CategoryData;
import org.emrgcore.gameserver.enums.CategoryType;
import org.emrgcore.gameserver.enums.ClassId;
import org.emrgcore.gameserver.enums.Race;
import org.emrgcore.gameserver.model.actor.templates.NpcTemplate;

public class VillageMasterFighter extends VillageMaster
{
	/**
	 * Creates a village master.
	 * @param template the village master NPC template
	 */
	public VillageMasterFighter(NpcTemplate template)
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
		return (pClass.getRace() == Race.HUMAN) || (pClass.getRace() == Race.ELF);
	}
	
	@Override
	protected final boolean checkVillageMasterTeachType(ClassId pClass)
	{
		if (pClass == null)
		{
			return false;
		}
		return CategoryData.getInstance().isInCategory(CategoryType.FIGHTER_GROUP, pClass.getId());
	}
}