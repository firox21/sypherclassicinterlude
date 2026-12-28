package org.syphercore.gameserver.model.actor.instance;

import java.util.List;

import org.syphercore.gameserver.enums.InstanceType;
import org.syphercore.gameserver.instancemanager.ZoneManager;
import org.syphercore.gameserver.model.actor.Creature;
import org.syphercore.gameserver.model.actor.Tower;
import org.syphercore.gameserver.model.actor.templates.NpcTemplate;
import org.syphercore.gameserver.model.zone.ZoneType;

/**
 * Class for Flame Control Tower instance.
 */
public class FlameTower extends Tower
{
	private int _upgradeLevel = 0;
	private List<Integer> _zoneList;
	
	public FlameTower(NpcTemplate template)
	{
		super(template);
		setInstanceType(InstanceType.FlameTower);
	}
	
	@Override
	public boolean doDie(Creature killer)
	{
		enableZones(false);
		return super.doDie(killer);
	}
	
	@Override
	public boolean deleteMe()
	{
		enableZones(false);
		return super.deleteMe();
	}
	
	public void enableZones(boolean value)
	{
		if ((_zoneList != null) && (_upgradeLevel != 0))
		{
			final int maxIndex = _upgradeLevel * 2;
			for (int i = 0; i < maxIndex; i++)
			{
				final ZoneType zone = ZoneManager.getInstance().getZoneById(_zoneList.get(i));
				if (zone != null)
				{
					zone.setEnabled(value);
				}
			}
		}
	}
	
	public void setUpgradeLevel(int level)
	{
		_upgradeLevel = level;
	}
	
	public void setZoneList(List<Integer> list)
	{
		_zoneList = list;
		enableZones(true);
	}
}