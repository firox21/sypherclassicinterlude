package handlers.effecthandlers;

import org.syphercore.commons.threads.ThreadPool;
import org.syphercore.gameserver.model.StatSet;
import org.syphercore.gameserver.model.actor.Creature;
import org.syphercore.gameserver.model.item.instance.Item;
import org.syphercore.gameserver.model.skill.Skill;
import org.syphercore.gameserver.model.stats.Stat;

public class MaxHp extends AbstractStatEffect
{
	private final boolean _heal;
	
	public MaxHp(StatSet params)
	{
		super(params, Stat.MAX_HP);
		
		_heal = params.getBoolean("heal", false);
	}
	
	@Override
	public void continuousInstant(Creature effector, Creature effected, Skill skill, Item item)
	{
		if (_heal)
		{
			final double maxHpBeforeBuff = effected.getMaxHp();
			ThreadPool.schedule(() ->
			{
				if (effected.canReceiveSkillHeal() && !effected.isHpBlocked())
				{
					switch (_mode)
					{
						case DIFF:
						{
							effected.setCurrentHp(effected.getCurrentHp() + _amount);
							break;
						}
						case PER:
						{
							effected.setCurrentHp(effected.getCurrentHp() + (maxHpBeforeBuff * (_amount / 100)));
							break;
						}
					}
				}
			}, 100);
		}
	}
}
