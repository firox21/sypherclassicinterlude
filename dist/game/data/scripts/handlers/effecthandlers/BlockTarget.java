package handlers.effecthandlers;

import org.syphercore.gameserver.model.StatSet;
import org.syphercore.gameserver.model.World;
import org.syphercore.gameserver.model.actor.Creature;
import org.syphercore.gameserver.model.effects.AbstractEffect;
import org.syphercore.gameserver.model.item.instance.Item;
import org.syphercore.gameserver.model.skill.Skill;

public class BlockTarget extends AbstractEffect
{
	public BlockTarget(StatSet params)
	{
	}
	
	@Override
	public void onStart(Creature effector, Creature effected, Skill skill, Item item)
	{
		effected.setTargetable(false);
		World.getInstance().forEachVisibleObject(effected, Creature.class, target ->
		{
			if ((target.getTarget() == effected))
			{
				target.setTarget(null);
			}
		});
	}
	
	@Override
	public void onExit(Creature effector, Creature effected, Skill skill)
	{
		effected.setTargetable(true);
	}
}
