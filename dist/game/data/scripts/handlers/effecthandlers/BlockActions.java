package handlers.effecthandlers;

import java.util.HashSet;
import java.util.Set;

import org.syphercore.gameserver.ai.CtrlEvent;
import org.syphercore.gameserver.ai.CtrlIntention;
import org.syphercore.gameserver.model.StatSet;
import org.syphercore.gameserver.model.actor.Creature;
import org.syphercore.gameserver.model.effects.AbstractEffect;
import org.syphercore.gameserver.model.effects.EffectFlag;
import org.syphercore.gameserver.model.effects.EffectType;
import org.syphercore.gameserver.model.item.instance.Item;
import org.syphercore.gameserver.model.skill.Skill;

/**
 * Block Actions effect implementation.
 */
public class BlockActions extends AbstractEffect
{
	private final Set<Integer> _allowedSkills = new HashSet<>();
	
	public BlockActions(StatSet params)
	{
		for (String skill : params.getString("allowedSkills", "").split(";"))
		{
			if (!skill.isEmpty())
			{
				_allowedSkills.add(Integer.parseInt(skill));
			}
		}
	}
	
	@Override
	public long getEffectFlags()
	{
		return _allowedSkills.isEmpty() ? EffectFlag.BLOCK_ACTIONS.getMask() : EffectFlag.CONDITIONAL_BLOCK_ACTIONS.getMask();
	}
	
	@Override
	public EffectType getEffectType()
	{
		return EffectType.BLOCK_ACTIONS;
	}
	
	@Override
	public void onStart(Creature effector, Creature effected, Skill skill, Item item)
	{
		if ((effected == null) || effected.isRaid())
		{
			return;
		}
		
		for (Integer skillId : _allowedSkills)
		{
			effected.addBlockActionsAllowedSkill(skillId);
		}
		
		effected.startParalyze();
		
		// Cancel running skill casters.
		effected.abortAllSkillCasters();
	}
	
	@Override
	public void onExit(Creature effector, Creature effected, Skill skill)
	{
		for (Integer skillId : _allowedSkills)
		{
			effected.removeBlockActionsAllowedSkill(skillId);
		}
		
		if (effected.isPlayable())
		{
			if (effected.isSummon())
			{
				if ((effector != null) && !effector.isDead())
				{
					if (effector.isPlayable() && (effected.asPlayer().getPvpFlag() == 0))
					{
						effected.disableCoreAI(false);
					}
					else
					{
						effected.asSummon().doAutoAttack(effector);
					}
				}
				else
				{
					effected.disableCoreAI(false);
				}
			}
			else
			{
				effected.getAI().setIntention(CtrlIntention.AI_INTENTION_ACTIVE);
			}
		}
		else
		{
			effected.getAI().notifyEvent(CtrlEvent.EVT_THINK);
		}
	}
}
