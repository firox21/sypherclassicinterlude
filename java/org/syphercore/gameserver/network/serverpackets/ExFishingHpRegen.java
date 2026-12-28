package org.syphercore.gameserver.network.serverpackets;

import org.syphercore.commons.network.WritableBuffer;
import org.syphercore.gameserver.model.actor.Creature;
import org.syphercore.gameserver.network.GameClient;
import org.syphercore.gameserver.network.ServerPackets;

public class ExFishingHpRegen extends ServerPacket
{
	private final Creature _creature;
	private final int _time;
	private final int _fishHP;
	private final int _hpMode;
	private final int _anim;
	private final int _goodUse;
	private final int _penalty;
	private final int _hpBarColor;
	
	public ExFishingHpRegen(Creature creature, int time, int fishHP, int hpMode, int goodUse, int anim, int penalty, int hpBarColor)
	{
		_creature = creature;
		_time = time;
		_fishHP = fishHP;
		_hpMode = hpMode;
		_goodUse = goodUse;
		_anim = anim;
		_penalty = penalty;
		_hpBarColor = hpBarColor;
	}
	
	@Override
	public void writeImpl(GameClient client, WritableBuffer buffer)
	{
		ServerPackets.EX_FISHING_HP_REGEN.writeId(this, buffer);
		buffer.writeInt(_creature.getObjectId());
		buffer.writeInt(_time);
		buffer.writeInt(_fishHP);
		buffer.writeByte(_hpMode); // 0 = HP stop counter-down, 1 = HP raise counter-up
		buffer.writeByte(_goodUse); // 0 = none, 1 = success, 2 = failed
		buffer.writeByte(_anim); // Anim: 0 = none, 1 = reeling, 2 = pumping
		buffer.writeInt(_penalty); // Penalty
		buffer.writeByte(_hpBarColor); // 0 = normal hp bar, 1 = purple hp bar
	}
}