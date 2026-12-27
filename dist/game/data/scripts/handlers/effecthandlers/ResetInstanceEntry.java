package handlers.effecthandlers;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

import org.emrgcore.gameserver.instancemanager.InstanceManager;
import org.emrgcore.gameserver.model.StatSet;
import org.emrgcore.gameserver.model.actor.Creature;
import org.emrgcore.gameserver.model.effects.AbstractEffect;
import org.emrgcore.gameserver.model.item.instance.Item;
import org.emrgcore.gameserver.model.skill.Skill;

public class ResetInstanceEntry extends AbstractEffect
{
	private final Set<Integer> _instanceId;
	
	public ResetInstanceEntry(StatSet params)
	{
		final String instanceIds = params.getString("instanceId", null);
		if ((instanceIds != null) && !instanceIds.isEmpty())
		{
			_instanceId = new HashSet<>();
			for (String id : instanceIds.split(";"))
			{
				_instanceId.add(Integer.parseInt(id));
			}
		}
		else
		{
			_instanceId = Collections.<Integer> emptySet();
		}
	}
	
	@Override
	public boolean isInstant()
	{
		return true;
	}
	
	@Override
	public void instant(Creature effector, Creature effected, Skill skill, Item item)
	{
		for (int instanceId : _instanceId)
		{
			InstanceManager.getInstance().deleteInstanceTime(effector.asPlayer(), instanceId);
			final String instanceName = InstanceManager.getInstance().getInstanceName(instanceId);
			effector.sendMessage(instanceName + " entry has been reset.");
		}
	}
}