package handlers.effecthandlers;

import org.emrgcore.gameserver.model.StatSet;
import org.emrgcore.gameserver.model.actor.Creature;
import org.emrgcore.gameserver.model.effects.AbstractEffect;
import org.emrgcore.gameserver.model.item.instance.Item;
import org.emrgcore.gameserver.model.skill.Skill;
import org.emrgcore.gameserver.model.skill.enums.Element;

public class ElementSeed extends AbstractEffect
{
	private final Element _element;
	
	public ElementSeed(StatSet params)
	{
		
		_element = Element.valueOf(params.getString("element"));
	}
	
	@Override
	public void onStart(Creature effector, Creature effected, Skill skill, Item item)
	{
		if ((effected == null) || !effected.isPlayer())
		{
			return;
		}
		
		effected.asPlayer().addElementSeed(_element);
	}
}
