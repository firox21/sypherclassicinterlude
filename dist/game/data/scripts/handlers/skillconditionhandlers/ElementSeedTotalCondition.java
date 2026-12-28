package handlers.skillconditionhandlers;

import org.syphercore.gameserver.model.StatSet;
import org.syphercore.gameserver.model.WorldObject;
import org.syphercore.gameserver.model.actor.Creature;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.skill.ISkillCondition;
import org.syphercore.gameserver.model.skill.Skill;
import org.syphercore.gameserver.model.skill.enums.Element;

public class ElementSeedTotalCondition implements ISkillCondition
{
	private final int _totalRequired;
	
	public ElementSeedTotalCondition(StatSet params)
	{
		_totalRequired = params.getInt("elementalSeeds");
	}
	
	@Override
	public boolean canUse(Creature caster, Skill skill, WorldObject target)
	{
		if (!caster.isPlayer())
		{
			return false;
		}
		
		Player player = caster.asPlayer();
		int totalSeeds = 0;
		for (Element element : Element.values())
		{
			totalSeeds += player.getElementSeedCount(element);
		}
		return totalSeeds >= _totalRequired;
	}
}
