package handlers.effecthandlers;

import java.util.HashSet;
import java.util.Set;

import org.emrgcore.commons.util.Rnd;
import org.emrgcore.gameserver.model.StatSet;
import org.emrgcore.gameserver.model.actor.Creature;
import org.emrgcore.gameserver.model.effects.AbstractEffect;
import org.emrgcore.gameserver.model.holders.TemplateChanceHolder;
import org.emrgcore.gameserver.model.item.instance.Item;
import org.emrgcore.gameserver.model.skill.Skill;

/**
 * Transformation type effect, which disables attack or use of skills.
 */
public class ChangeBody extends AbstractEffect
{
	private final Set<TemplateChanceHolder> _transformations = new HashSet<>();
	
	public ChangeBody(StatSet params)
	{
		for (StatSet item : params.getList("templates", StatSet.class))
		{
			_transformations.add(new TemplateChanceHolder(item.getInt(".templateId"), item.getInt(".minChance"), item.getInt(".maxChance")));
		}
	}
	
	@Override
	public boolean canStart(Creature effector, Creature effected, Skill skill)
	{
		return !effected.isDoor();
	}
	
	@Override
	public void onStart(Creature effector, Creature effected, Skill skill, Item item)
	{
		final int chance = Rnd.get(100);
		for (TemplateChanceHolder holder : _transformations)
		{
			if (holder.calcChance(chance))
			{
				effected.transform(holder.getTemplateId(), false);
				return;
			}
		}
	}
	
	@Override
	public void onExit(Creature effector, Creature effected, Skill skill)
	{
		effected.stopTransformation(false);
	}
}
