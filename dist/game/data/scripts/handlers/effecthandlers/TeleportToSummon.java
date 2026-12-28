package handlers.effecthandlers;

import org.syphercore.gameserver.ai.CtrlIntention;
import org.syphercore.gameserver.enums.FlyType;
import org.syphercore.gameserver.geoengine.GeoEngine;
import org.syphercore.gameserver.model.Location;
import org.syphercore.gameserver.model.StatSet;
import org.syphercore.gameserver.model.actor.Creature;
import org.syphercore.gameserver.model.actor.Summon;
import org.syphercore.gameserver.model.effects.AbstractEffect;
import org.syphercore.gameserver.model.effects.EffectType;
import org.syphercore.gameserver.model.item.instance.Item;
import org.syphercore.gameserver.model.skill.Skill;
import org.syphercore.gameserver.network.serverpackets.FlyToLocation;
import org.syphercore.gameserver.network.serverpackets.ValidateLocation;
import org.syphercore.gameserver.util.Util;

/**
 * Teleport To Target effect implementation.
 */
public class TeleportToSummon extends AbstractEffect
{
	private final double _maxDistance;
	
	public TeleportToSummon(StatSet params)
	{
		_maxDistance = params.getDouble("distance", -1);
	}
	
	@Override
	public EffectType getEffectType()
	{
		return EffectType.TELEPORT_TO_TARGET;
	}
	
	@Override
	public boolean isInstant()
	{
		return true;
	}
	
	@Override
	public boolean canStart(Creature effector, Creature effected, Skill skill)
	{
		return effected.hasServitors();
	}
	
	@Override
	public void instant(Creature effector, Creature effected, Skill skill, Item item)
	{
		final Summon summon = effected.asPlayer().getFirstServitor();
		
		if ((_maxDistance > 0) && (effector.calculateDistance2D(summon) >= _maxDistance))
		{
			return;
		}
		
		final int px = summon.getX();
		final int py = summon.getY();
		double ph = Util.convertHeadingToDegree(summon.getHeading());
		
		ph += 180;
		if (ph > 360)
		{
			ph -= 360;
		}
		
		ph = (Math.PI * ph) / 180;
		final int x = (int) (px + (25 * Math.cos(ph)));
		final int y = (int) (py + (25 * Math.sin(ph)));
		final int z = summon.getZ();
		
		final Location loc = GeoEngine.getInstance().getValidLocation(effector.getX(), effector.getY(), effector.getZ(), x, y, z, effector.getInstanceWorld());
		
		effector.getAI().setIntention(CtrlIntention.AI_INTENTION_IDLE);
		effector.broadcastPacket(new FlyToLocation(effector, loc.getX(), loc.getY(), loc.getZ(), FlyType.DUMMY));
		effector.abortAttack();
		effector.abortCast();
		effector.setXYZ(loc);
		effector.broadcastPacket(new ValidateLocation(effector));
		effected.revalidateZone(true);
	}
}
