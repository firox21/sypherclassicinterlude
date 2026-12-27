package org.emrgcore.gameserver.model.actor.instance;

import org.emrgcore.gameserver.enums.InstanceType;
import org.emrgcore.gameserver.model.actor.templates.NpcTemplate;

public class RiftInvader extends Monster
{
	// Not longer needed since rift monster targeting control now is handled by the room zones for any mob
	public RiftInvader(NpcTemplate template)
	{
		super(template);
		setInstanceType(InstanceType.RiftInvader);
	}
}
