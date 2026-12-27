package handlers.effecthandlers;

import org.emrgcore.gameserver.data.xml.SkillData;
import org.emrgcore.gameserver.handler.TargetHandler;
import org.emrgcore.gameserver.model.StatSet;
import org.emrgcore.gameserver.model.WorldObject;
import org.emrgcore.gameserver.model.actor.Creature;
import org.emrgcore.gameserver.model.effects.AbstractEffect;
import org.emrgcore.gameserver.model.holders.SkillHolder;
import org.emrgcore.gameserver.model.item.instance.Item;
import org.emrgcore.gameserver.model.skill.Skill;
import org.emrgcore.gameserver.model.skill.SkillCaster;
import org.emrgcore.gameserver.model.skill.targets.TargetType;

/**
 * Trigger Skill effect implementation.
 */
public class TriggerSkill extends AbstractEffect
{
	private final SkillHolder _skill;
	private final TargetType _targetType;
	private final boolean _adjustLevel;
	
	public TriggerSkill(StatSet params)
	{
		_skill = new SkillHolder(params.getInt("skillId"), params.getInt("skillLevel", 1));
		_targetType = params.getEnum("targetType", TargetType.class, TargetType.TARGET);
		_adjustLevel = params.getBoolean("adjustLevel", false);
	}
	
	@Override
	public boolean isInstant()
	{
		return true;
	}
	
	@Override
	public void instant(Creature effector, Creature effected, Skill skill, Item item)
	{
		if ((effected == null) || !effected.isCreature() || !effector.isPlayer())
		{
			return;
		}
		
		final Skill triggerSkill = _adjustLevel ? SkillData.getInstance().getSkill(_skill.getSkillId(), skill.getLevel(), skill.getSubLevel()) : _skill.getSkill();
		if (triggerSkill == null)
		{
			return;
		}
		
		WorldObject target = null;
		try
		{
			target = TargetHandler.getInstance().getHandler(_targetType).getTarget(effector, effected, triggerSkill, false, false, false);
		}
		catch (Exception e)
		{
			LOGGER.warning("Exception in ITargetTypeHandler.getTarget(): " + e.getMessage());
		}
		
		if ((target == null) || !target.isCreature())
		{
			return;
		}
		
		// final SkillUseHolder queuedSkill = effector.asPlayer().getQueuedSkill();
		// if (queuedSkill != null)
		// {
		// ThreadPool.schedule(() -> effector.asPlayer().setQueuedSkill(queuedSkill.getSkill(), queuedSkill.getItem(), queuedSkill.isCtrlPressed(), queuedSkill.isShiftPressed()), 10);
		// }
		// effector.asPlayer().setQueuedSkill(triggerSkill, null, false, false);
		
		// Removed above delayed queuedSkill code. Just trigger cast.
		SkillCaster.triggerCast(effector, effected, _skill.getSkill());
	}
}
