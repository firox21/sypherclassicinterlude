package handlers.targethandlers.affectobject;

import org.emrgcore.gameserver.data.xml.CategoryData;
import org.emrgcore.gameserver.enums.CategoryType;
import org.emrgcore.gameserver.handler.IAffectObjectHandler;
import org.emrgcore.gameserver.model.actor.Creature;
import org.emrgcore.gameserver.model.skill.targets.AffectObject;

public class WyvernObject implements IAffectObjectHandler
{
	@Override
	public boolean checkAffectedObject(Creature creature, Creature target)
	{
		// TODO Check if this is proper. Not sure if this is the object we are looking for.
		return CategoryData.getInstance().isInCategory(CategoryType.WYVERN_GROUP, target.getId());
	}
	
	@Override
	public Enum<AffectObject> getAffectObjectType()
	{
		return AffectObject.WYVERN_OBJECT;
	}
}
