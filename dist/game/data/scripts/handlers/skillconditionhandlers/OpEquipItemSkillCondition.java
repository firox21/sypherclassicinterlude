package handlers.skillconditionhandlers;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.syphercore.gameserver.enums.SkillConditionAffectType;
import org.syphercore.gameserver.model.StatSet;
import org.syphercore.gameserver.model.WorldObject;
import org.syphercore.gameserver.model.actor.Creature;
import org.syphercore.gameserver.model.skill.ISkillCondition;
import org.syphercore.gameserver.model.skill.Skill;

public class OpEquipItemSkillCondition implements ISkillCondition
{
	private final Set<Integer> _itemIds = new HashSet<>();
	private final SkillConditionAffectType _affectType;
	
	public OpEquipItemSkillCondition(StatSet params)
	{
		final List<Integer> itemIds = params.getList("itemIds", Integer.class);
		if (itemIds != null)
		{
			_itemIds.addAll(itemIds);
		}
		else
		{
			_itemIds.add(params.getInt("itemId"));
		}
		_affectType = params.getEnum("affectType", SkillConditionAffectType.class);
	}
	
	@Override
	public boolean canUse(Creature caster, Skill skill, WorldObject target)
	{
		switch (_affectType)
		{
			case CASTER:
			{
				for (int itemId : _itemIds)
				{
					if (caster.getInventory().isItemEquipped(itemId))
					{
						return true;
					}
				}
				break;
			}
			case TARGET:
			{
				if ((target != null) && target.isPlayer())
				{
					for (int itemId : _itemIds)
					{
						if (target.asPlayer().getInventory().isItemEquipped(itemId))
						{
							return true;
						}
					}
				}
				break;
			}
			case BOTH:
			{
				if ((target != null) && target.isPlayer())
				{
					for (int itemId : _itemIds)
					{
						if (target.asPlayer().getInventory().isItemEquipped(itemId))
						{
							for (int id : _itemIds)
							{
								if (caster.getInventory().isItemEquipped(id))
								{
									return true;
								}
							}
						}
					}
				}
				break;
			}
		}
		return false;
	}
}
