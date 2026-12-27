package handlers.effecthandlers;

import org.emrgcore.gameserver.ai.CtrlEvent;
import org.emrgcore.gameserver.model.StatSet;
import org.emrgcore.gameserver.model.actor.Creature;
import org.emrgcore.gameserver.model.effects.AbstractEffect;
import org.emrgcore.gameserver.model.effects.EffectFlag;
import org.emrgcore.gameserver.model.item.instance.Item;
import org.emrgcore.gameserver.model.skill.Skill;

/**
 * Physical Mute effect implementation.
 */
public class PhysicalMute extends AbstractEffect
{
	public PhysicalMute(StatSet params)
	{
	}
	
	@Override
	public long getEffectFlags()
	{
		return EffectFlag.PSYCHICAL_MUTED.getMask();
	}
	
	@Override
	public void onStart(Creature effector, Creature effected, Skill skill, Item item)
	{
		if ((effected == null) || effected.isRaid())
		{
			return;
		}
		effected.getAI().notifyEvent(CtrlEvent.EVT_MUTED);
	}
}
