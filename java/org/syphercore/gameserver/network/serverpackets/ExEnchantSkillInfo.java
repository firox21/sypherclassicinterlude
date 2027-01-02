package org.syphercore.gameserver.network.serverpackets;

import java.util.Set;

import org.syphercore.commons.network.WritableBuffer;
import org.syphercore.gameserver.data.xml.EnchantSkillGroupsData;
import org.syphercore.gameserver.network.GameClient;
import org.syphercore.gameserver.network.ServerPackets;

public class ExEnchantSkillInfo extends ServerPacket
{
	private final Set<Integer> _routes;
	private final int _skillId;
	private final int _skillLevel;
	private final int _skillSubLevel;
	private final int _currentSubLevel;
	
	public ExEnchantSkillInfo(int skillId, int skillLevel, int skillSubLevel, int currentSubLevel)
	{
		_skillId = skillId;
		_skillLevel = skillLevel;
		_skillSubLevel = skillSubLevel;
		_currentSubLevel = currentSubLevel;
		_routes = EnchantSkillGroupsData.getInstance().getRouteForSkill(_skillId, _skillLevel);
	}
	
	@Override
	public void writeImpl(GameClient client, WritableBuffer buffer)
	{
		ServerPackets.EX_ENCHANT_SKILL_INFO.writeId(this, buffer);
		buffer.writeInt(_skillId);
		buffer.writeShort(_skillLevel);
		buffer.writeShort(_skillSubLevel);
		buffer.writeInt((_skillSubLevel == 0) || ((_skillSubLevel % 1000) < EnchantSkillGroupsData.getInstance().getMaxEnchantLevel(_skillId, _skillLevel, _skillSubLevel / 1000)));
		buffer.writeInt(_skillSubLevel > 1000);
		buffer.writeInt(_routes.size());
		_routes.forEach(route ->
		{
			final int routeId = route / 1000;
			final int currentRouteId = _skillSubLevel / 1000;
			final int subLevel = _currentSubLevel > 0 ? (route + (_currentSubLevel % 1000)) - 1 : route;
			buffer.writeShort(_skillLevel);
			buffer.writeShort(currentRouteId != routeId ? Math.min(subLevel, route + (EnchantSkillGroupsData.getInstance().getMaxEnchantLevel(_skillId, _skillLevel, routeId) - 1)) : Math.min(subLevel + 1, route + (EnchantSkillGroupsData.getInstance().getMaxEnchantLevel(_skillId, _skillLevel, routeId) - 1)));
		});
	}
}
