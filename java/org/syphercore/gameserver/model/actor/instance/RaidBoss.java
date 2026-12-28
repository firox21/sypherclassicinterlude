package org.syphercore.gameserver.model.actor.instance;

import org.syphercore.Config;
import org.syphercore.gameserver.enums.InstanceType;
import org.syphercore.gameserver.model.actor.templates.NpcTemplate;
import org.syphercore.gameserver.network.serverpackets.PlaySound;

/**
 * This class manages all RaidBoss.<br>
 * In a group mob, there are one master called RaidBoss and several slaves called Minions.
 */
public class RaidBoss extends Monster {
	private boolean _useRaidCurse = true;

	public RaidBoss(final NpcTemplate template) {
		super(template);
		setInstanceType(InstanceType.RaidBoss);
		setIsRaid(true);
		setLethalable(false);
	}

	public @Override void onSpawn() {
		super.onSpawn();
		setRandomWalking(false);
		broadcastPacket(new PlaySound(1, getParameters().getString("RaidSpawnMusic", "Rm01_A"), 0, 0, 0, 0, 0));
	}

	public @Override final int getVitalityPoints(final int level, final double exp, final boolean isBoss) {
		return -super.getVitalityPoints(level, exp, isBoss);
	}

	public @Override final boolean useVitalityRate() {
		return Config.RAIDBOSS_USE_VITALITY;
	}

	public @Override boolean giveRaidCurse() {
		return _useRaidCurse;
	}

	public void setUseRaidCurse(final boolean value) {
		_useRaidCurse = value;
	}
}