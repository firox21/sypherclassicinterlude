package org.syphercore.gameserver.model.actor.instance;

import org.syphercore.gameserver.ai.ControllableMobAI;
import org.syphercore.gameserver.ai.CreatureAI;
import org.syphercore.gameserver.enums.InstanceType;
import org.syphercore.gameserver.model.actor.Creature;
import org.syphercore.gameserver.model.actor.templates.NpcTemplate;

public class ControllableMob extends Monster
{
	private boolean _isInvul;
	
	@Override
	public boolean isAggressive()
	{
		return true;
	}
	
	@Override
	public int getAggroRange()
	{
		// force mobs to be aggro
		return 500;
	}
	
	public ControllableMob(NpcTemplate template)
	{
		super(template);
		setInstanceType(InstanceType.ControllableMob);
	}
	
	@Override
	protected CreatureAI initAI()
	{
		return new ControllableMobAI(this);
	}
	
	@Override
	public void detachAI()
	{
		// do nothing, AI of controllable mobs can't be detached automatically
	}
	
	@Override
	public boolean isInvul()
	{
		return _isInvul;
	}
	
	@Override
	public void setInvul(boolean isInvul)
	{
		_isInvul = isInvul;
	}
	
	@Override
	public boolean doDie(Creature killer)
	{
		if (!super.doDie(killer))
		{
			return false;
		}
		
		setAI(null);
		return true;
	}
}