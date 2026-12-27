package handlers.skillconditionhandlers;

import org.emrgcore.gameserver.model.StatSet;
import org.emrgcore.gameserver.model.WorldObject;
import org.emrgcore.gameserver.model.actor.Creature;
import org.emrgcore.gameserver.model.skill.ISkillCondition;
import org.emrgcore.gameserver.model.skill.Skill;
import org.emrgcore.gameserver.network.SystemMessageId;

public class ConsumeBodySkillCondition implements ISkillCondition
{
	public ConsumeBodySkillCondition(StatSet params)
	{
	}
	
	@Override
	public boolean canUse(Creature caster, Skill skill, WorldObject target)
	{
		if ((target != null) && (target.isMonster() || target.isSummon()))
		{
			final Creature creature = target.asCreature();
			if (creature.isDead() && creature.isSpawned())
			{
				return true;
			}
		}
		
		if (caster.isPlayer())
		{
			caster.sendPacket(SystemMessageId.INVALID_TARGET);
		}
		return false;
	}
}
